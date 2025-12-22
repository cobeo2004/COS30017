import {
  Injectable,
  Logger,
  NotFoundException,
  ForbiddenException,
  BadRequestException,
} from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { RoomsService } from '../rooms/rooms.service';
import { Message } from './entities/message.entity';
import { MessagesPaginated } from './dto/messages-paginated.output';
import { CreateMessageInput } from './dto/create-message.input';
import { DeleteMessageInput } from './dto/delete-message.input';
import { PubSub } from 'graphql-subscriptions';
import { Inject } from '@nestjs/common';
import { MessageEvents } from './types/message-events';
import { NotificationsService } from '../notifications/notifications.service';

@Injectable()
export class MessagesService {
  private readonly logger = new Logger(MessagesService.name);
  private static readonly MESSAGE_EVENT = 'MESSAGE_EVENT';

  constructor(
    private readonly prisma: PrismaService,
    private readonly roomsService: RoomsService,
    private readonly notificationsService: NotificationsService,
    @Inject('PUB_SUB') private readonly pubSub: PubSub,
  ) {}

  private async publishMessageEvent(
    action: MessageEvents,
    message: Message,
    roomId: string,
  ): Promise<void> {
    await this.pubSub.publish(`${MessagesService.MESSAGE_EVENT}_${roomId}`, {
      messageEvent: {
        action,
        message,
        roomId,
      },
    });
  }

  async findByRoom(
    roomId: string,
    userId: string,
    limit: number,
    offset: number,
  ): Promise<MessagesPaginated> {
    try {
      // Verify user is a member of the room
      const isMember = await this.roomsService.isMember(userId, roomId);
      if (!isMember) {
        throw new ForbiddenException('You are not a member of this room');
      }

      // Get messages with author and replyTo relations
      const messages = await this.prisma.message.findMany({
        where: {
          roomId,
        },
        include: {
          author: true,
          replyTo: {
            include: {
              author: true,
            },
          },
        },
        orderBy: {
          createdAt: 'desc',
        },
        take: limit,
        skip: offset,
      });

      // Get total count
      const total = await this.prisma.message.count({
        where: {
          roomId,
        },
      });

      const hasMore = offset + limit < total;

      this.logger.log(
        `Retrieved ${messages.length} messages for room ${roomId}`,
      );

      return {
        messages,
        total,
        limit,
        offset,
        hasMore,
      };
    } catch (error) {
      this.logger.error(`Error finding messages for room: ${error}`);
      throw error;
    }
  }

  async create(authorId: string, input: CreateMessageInput): Promise<Message> {
    try {
      const { roomId, content, imageUrl, replyToId } = input;

      // Verify user is a member of the room
      const isMember = await this.roomsService.isMember(authorId, roomId);
      if (!isMember) {
        throw new ForbiddenException('You are not a member of this room');
      }

      // Validate that at least content or imageUrl is provided
      if (!content && !imageUrl) {
        throw new BadRequestException(
          'Message must have either content or imageUrl',
        );
      }

      // If replyToId is provided, validate it exists and is in the same room
      if (replyToId) {
        const parentMessage = await this.prisma.message.findUnique({
          where: { id: replyToId },
        });

        if (!parentMessage) {
          throw new NotFoundException('Reply target message not found');
        }

        if (parentMessage.roomId !== roomId) {
          throw new BadRequestException(
            'Cannot reply to message from different room',
          );
        }
      }

      // Create the message
      const message = await this.prisma.message.create({
        data: {
          content,
          imageUrl,
          authorId,
          roomId,
          replyToId,
        },
        include: {
          author: true,
          replyTo: {
            include: {
              author: true,
            },
          },
        },
      });

      this.logger.log(
        `Created message ${message.id} in room ${roomId} by user ${authorId}`,
      );

      // Publish message event to subscribers
      await this.publishMessageEvent(
        MessageEvents.MESSAGE_ADDED,
        message,
        roomId,
      );

      // Send push notification to room members
      const notificationContent = content || 'Image';
      await this.notificationsService.sendMessageNotification(
        roomId,
        authorId,
        message.author.name || 'Anonymous',
        notificationContent,
      );

      return message;
    } catch (error) {
      this.logger.error(`Error creating message: ${error}`);
      throw error;
    }
  }

  async delete(userId: string, input: DeleteMessageInput): Promise<Message> {
    try {
      const { messageId } = input;

      // Find the message
      const message = await this.prisma.message.findUnique({
        where: { id: messageId },
        include: {
          author: true,
          replyTo: {
            include: {
              author: true,
            },
          },
        },
      });

      if (!message) {
        throw new NotFoundException('Message not found');
      }

      // Verify user is the author of the message
      if (message.authorId !== userId) {
        throw new ForbiddenException('You can only delete your own messages');
      }

      // Delete the message (cascade will handle replies if needed)
      await this.prisma.message.delete({
        where: { id: messageId },
      });

      this.logger.log(
        `Deleted message ${messageId} from room ${message.roomId} by user ${userId}`,
      );

      // Publish delete event to subscribers
      await this.publishMessageEvent(
        MessageEvents.MESSAGE_DELETED,
        message,
        message.roomId,
      );

      return message;
    } catch (error) {
      this.logger.error(`Error deleting message: ${error}`);
      throw error;
    }
  }
}
