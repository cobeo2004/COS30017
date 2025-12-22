import { Injectable, Logger, Inject } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { FirebaseService } from 'src/providers/firebase.provider';
import { NotificationType, RoomEvents } from './notification.type';

export type RoomEventType = 'USER_JOINED' | 'USER_LEFT' | 'ROOM_DELETED';

@Injectable()
export class NotificationsService {
  private readonly logger = new Logger(NotificationsService.name);

  constructor(
    @Inject('FIREBASE_APP') private readonly firebaseApp: FirebaseService,
    private readonly prisma: PrismaService,
  ) {}

  async sendMessageNotification(
    roomId: string,
    senderId: string,
    senderName: string,
    messageContent: string,
  ): Promise<void> {
    try {
      // Get all room members (excluding sender)
      const members = await this.prisma.roomMember.findMany({
        where: {
          roomId,
          userId: {
            not: senderId,
          },
        },
        include: {
          user: {
            include: {
              deviceTokens: true,
            },
          },
        },
      });

      // Extract device tokens
      const deviceTokens = members
        .flatMap((member) => member.user.deviceTokens)
        .map((token) => token.token)
        .filter(Boolean);

      if (deviceTokens.length === 0) {
        this.logger.log(`No device tokens found for room ${roomId}`);
        return;
      }

      // Get room details
      const room = await this.prisma.room.findUnique({
        where: { id: roomId },
        select: { name: true },
      });

      if (!room) {
        this.logger.error(`Room ${roomId} not found for notification`);
        return;
      }

      // Send multicast notification
      const message = {
        notification: {
          title: room.name,
          body: `${senderName}: ${messageContent}`,
        },
        data: {
          roomId,
          senderId,
          type: NotificationType.MESSAGE_EVENT,
        },
        tokens: deviceTokens,
      };

      const response = await this.firebaseApp
        .getApp()
        .messaging()
        .sendEachForMulticast(message);

      this.logger.log(
        `Message notification sent to ${response.successCount} out of ${deviceTokens.length} devices`,
      );

      // Handle failed tokens
      if (response.failureCount > 0) {
        const failedTokens = response.responses
          .filter((resp) => !resp.success)
          .map((_resp: any, index: number) => deviceTokens[index]);

        this.logger.warn(
          `Failed to send notifications to tokens: ${failedTokens.join(', ')}`,
        );

        // Optionally: Clean up invalid tokens from database
        await this.cleanupInvalidTokens(failedTokens);
      }
    } catch (error) {
      this.logger.error(`Error sending message notification: ${error}`);
    }
  }

  async sendRoomEventNotification(
    roomId: string,
    eventType: RoomEvents,
    userId: string,
    userName: string,
  ): Promise<void> {
    try {
      // Get all room members (excluding the user who triggered the event)
      const members = await this.prisma.roomMember.findMany({
        where: {
          roomId,
          userId: {
            not: userId,
          },
        },
        include: {
          user: {
            include: {
              deviceTokens: true,
            },
          },
        },
      });

      // Extract device tokens
      const deviceTokens = members
        .flatMap((member) => member.user.deviceTokens)
        .map((token) => token.token)
        .filter(Boolean);

      if (deviceTokens.length === 0) {
        this.logger.log(`No device tokens found for room ${roomId}`);
        return;
      }

      // Get room details
      const room = await this.prisma.room.findUnique({
        where: { id: roomId },
        select: { name: true },
      });

      if (!room) {
        this.logger.error(`Room ${roomId} not found for notification`);
        return;
      }

      // Create notification content based on event type
      let notificationBody = '';
      switch (eventType) {
        case RoomEvents.USER_JOINED:
          notificationBody = `${userName} joined the room`;
          break;
        case RoomEvents.USER_LEFT:
          notificationBody = `${userName} left the room`;
          break;
        case RoomEvents.ROOM_DELETED:
          notificationBody = `${userName} deleted the room`;
          break;
        default:
          notificationBody = `${userName} performed an action in ${room.name}`;
      }

      // Send multicast notification
      const message = {
        notification: {
          title: room.name,
          body: notificationBody,
        },
        data: {
          roomId,
          userId,
          eventType,
          type: NotificationType.ROOM_EVENT,
        },
        tokens: deviceTokens,
      };

      const response = await this.firebaseApp
        .getApp()
        .messaging()
        .sendEachForMulticast(message);

      this.logger.log(
        `Room event notification (${eventType}) sent to ${response.successCount} out of ${deviceTokens.length} devices`,
      );

      // Handle failed tokens
      if (response.failureCount > 0) {
        const failedTokens = response.responses
          .filter((resp) => !resp.success)
          .map((resp, index) => deviceTokens[index]);

        this.logger.warn(
          `Failed to send notifications to tokens: ${failedTokens.join(', ')}`,
        );

        // Optionally: Clean up invalid tokens from database
        await this.cleanupInvalidTokens(failedTokens);
      }
    } catch (error) {
      this.logger.error(`Error sending room event notification: ${error}`);
    }
  }

  private async cleanupInvalidTokens(invalidTokens: string[]): Promise<void> {
    try {
      await this.prisma.deviceToken.deleteMany({
        where: {
          token: {
            in: invalidTokens,
          },
        },
      });

      this.logger.log(
        `Cleaned up ${invalidTokens.length} invalid device tokens`,
      );
    } catch (error) {
      this.logger.error(`Error cleaning up invalid tokens: ${error}`);
    }
  }
}
