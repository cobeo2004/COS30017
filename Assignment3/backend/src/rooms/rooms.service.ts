import {
  Injectable,
  Logger,
  NotFoundException,
  ForbiddenException,
} from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { Room } from './entities/room.entity';
import { RoomWithMembership } from './entities/room-with-membership.entity';
import { CreateRoomInput } from './dto/create-room.input';
import { NotificationsService } from '../notifications/notifications.service';
import { RoomEvents } from 'src/notifications/notification.type';

@Injectable()
export class RoomsService {
  private readonly logger = new Logger(RoomsService.name);

  constructor(
    private readonly prisma: PrismaService,
    private readonly notificationsService: NotificationsService,
  ) {}

  async findAll(userId: string): Promise<RoomWithMembership[]> {
    try {
      const rooms = await this.prisma.room.findMany({
        include: {
          _count: {
            select: {
              members: true,
            },
          },
          members: {
            where: {
              userId,
            },
            select: {
              id: true,
            },
          },
        },
        orderBy: {
          createdAt: 'desc',
        },
      });

      return rooms.map((room) => ({
        ...room,
        isMember: room.members.length > 0,
        memberCount: room._count.members,
      }));
    } catch (error) {
      this.logger.error(`Error finding all rooms: ${error}`);
      throw error;
    }
  }

  async findMyRooms(userId: string): Promise<Room[]> {
    try {
      const memberships = await this.prisma.roomMember.findMany({
        where: {
          userId,
        },
        include: {
          room: true,
        },
        orderBy: {
          joinedAt: 'desc',
        },
      });

      return memberships.map((membership) => membership.room);
    } catch (error) {
      this.logger.error(`Error finding user rooms: ${error}`);
      throw error;
    }
  }

  async findOne(roomId: string, userId: string): Promise<Room> {
    try {
      // First check if user is a member
      const isMember = await this.isMember(userId, roomId);
      if (!isMember) {
        throw new ForbiddenException('You are not a member of this room');
      }

      const room = await this.prisma.room.findUnique({
        where: {
          id: roomId,
        },
      });

      if (!room) {
        throw new NotFoundException('Room not found');
      }

      return room;
    } catch (error) {
      this.logger.error(`Error finding room: ${error}`);
      throw error;
    }
  }

  async create(userId: string, data: CreateRoomInput): Promise<Room> {
    try {
      const room = await this.prisma.room.create({
        data: {
          ...data,
          createdById: userId,
        },
      });

      // Automatically add creator as first member
      await this.prisma.roomMember.create({
        data: {
          userId,
          roomId: room.id,
        },
      });

      this.logger.log(`Created room ${room.id} by user ${userId}`);
      return room;
    } catch (error) {
      this.logger.error(`Error creating room: ${error}`);
      throw error;
    }
  }

  async join(userId: string, roomId: string): Promise<void> {
    try {
      // Check if room exists
      const room = await this.prisma.room.findUnique({
        where: { id: roomId },
      });

      if (!room) {
        throw new NotFoundException('Room not found');
      }

      // Check if user is already a member
      const existingMembership = await this.prisma.roomMember.findUnique({
        where: {
          userId_roomId: {
            userId,
            roomId,
          },
        },
      });

      if (existingMembership) {
        this.logger.log(`User ${userId} is already a member of room ${roomId}`);
        return;
      }

      // Add user to room
      await this.prisma.roomMember.create({
        data: {
          userId,
          roomId,
        },
      });

      // Get user information for notification
      const user = await this.prisma.user.findUnique({
        where: { id: userId },
        select: { name: true },
      });

      // Send notification to room members
      await this.notificationsService.sendRoomEventNotification(
        roomId,
        RoomEvents.USER_JOINED,
        userId,
        user?.name || 'Anonymous',
      );

      this.logger.log(`User ${userId} joined room ${roomId}`);
    } catch (error) {
      this.logger.error(`Error joining room: ${error}`);
      throw error;
    }
  }

  async leave(userId: string, roomId: string): Promise<void> {
    try {
      // Check if room exists
      const room = await this.prisma.room.findUnique({
        where: { id: roomId },
      });

      if (!room) {
        throw new NotFoundException('Room not found');
      }

      // Check if user is a member
      const membership = await this.prisma.roomMember.findUnique({
        where: {
          userId_roomId: {
            userId,
            roomId,
          },
        },
      });

      if (!membership) {
        this.logger.log(`User ${userId} is not a member of room ${roomId}`);
        return;
      }

      // Remove user from room
      await this.prisma.roomMember.delete({
        where: {
          userId_roomId: {
            userId,
            roomId,
          },
        },
      });

      // Get user information for notification
      const user = await this.prisma.user.findUnique({
        where: { id: userId },
        select: { name: true },
      });

      // Send notification to remaining room members
      await this.notificationsService.sendRoomEventNotification(
        roomId,
        RoomEvents.USER_LEFT,
        userId,
        user?.name || 'Anonymous',
      );

      this.logger.log(`User ${userId} left room ${roomId}`);
    } catch (error) {
      this.logger.error(`Error leaving room: ${error}`);
      throw error;
    }
  }

  async delete(userId: string, roomId: string): Promise<void> {
    try {
      // Check if room exists and user is the creator
      const room = await this.prisma.room.findUnique({
        where: { id: roomId },
      });

      if (!room) {
        throw new NotFoundException('Room not found');
      }

      if (room.createdById !== userId) {
        throw new ForbiddenException('Only room creator can delete the room');
      }

      // Get user information for notification
      const user = await this.prisma.user.findUnique({
        where: { id: userId },
        select: { name: true },
      });

      // Send notification to room members before deletion
      await this.notificationsService.sendRoomEventNotification(
        roomId,
        RoomEvents.ROOM_DELETED,
        userId,
        user?.name || 'Anonymous',
      );

      // Delete the room (cascade will handle members and messages)
      await this.prisma.room.delete({
        where: { id: roomId },
      });

      this.logger.log(`Room ${roomId} deleted by user ${userId}`);
    } catch (error) {
      this.logger.error(`Error deleting room: ${error}`);
      throw error;
    }
  }

  async isMember(userId: string, roomId: string): Promise<boolean> {
    try {
      const membership = await this.prisma.roomMember.findUnique({
        where: {
          userId_roomId: {
            userId,
            roomId,
          },
        },
      });

      return !!membership;
    } catch (error) {
      this.logger.error(`Error checking membership: ${error}`);
      throw error;
    }
  }

  async getMemberCount(roomId: string): Promise<number> {
    try {
      const count = await this.prisma.roomMember.count({
        where: {
          roomId,
        },
      });

      return count;
    } catch (error) {
      this.logger.error(`Error getting member count: ${error}`);
      throw error;
    }
  }
}
