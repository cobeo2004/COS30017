import { Injectable, Logger } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { User } from './entities/user.entity';
import { UpdateProfileInput } from './dto/update-profile.input';

@Injectable()
export class UsersService {
  private readonly logger = new Logger(UsersService.name);

  constructor(private readonly prisma: PrismaService) {}

  async findOrCreateByClerkId(
    clerkId: string,
    email: string,
    name?: string,
    avatarUrl?: string,
  ): Promise<User> {
    try {
      // First try to find existing user
      const existingUser = await this.prisma.user.findUnique({
        where: { clerkId },
      });

      if (existingUser) {
        return existingUser;
      }

      // Create new user if not found
      const newUser = await this.prisma.user.create({
        data: {
          clerkId,
          email,
          name,
          avatarUrl,
        },
      });

      this.logger.log(`Created new user with clerkId: ${clerkId}`);
      return newUser;
    } catch (error) {
      this.logger.error(`Error in findOrCreateByClerkId: ${error}`);
      throw error;
    }
  }

  async findById(id: string): Promise<User | null> {
    try {
      return await this.prisma.user.findUnique({
        where: { id },
      });
    } catch (error) {
      this.logger.error(`Error finding user by id: ${error}`);
      throw error;
    }
  }

  async findByClerkId(clerkId: string): Promise<User | null> {
    try {
      return await this.prisma.user.findUnique({
        where: { clerkId },
      });
    } catch (error) {
      this.logger.error(`Error finding user by clerkId: ${error}`);
      throw error;
    }
  }

  async findByEmail(email: string): Promise<User | null> {
    try {
      return await this.prisma.user.findUnique({
        where: { email },
      });
    } catch (error) {
      this.logger.error(`Error finding user by email: ${error}`);
      throw error;
    }
  }

  async updateProfile(userId: string, data: UpdateProfileInput): Promise<User> {
    try {
      const updatedUser = await this.prisma.user.update({
        where: { id: userId },
        data: {
          ...(data.name && { name: data.name }),
          ...(data.avatarUrl && { avatarUrl: data.avatarUrl }),
        },
      });

      this.logger.log(`Updated profile for user: ${userId}`);
      return updatedUser;
    } catch (error) {
      this.logger.error(`Error updating user profile: ${error}`);
      throw error;
    }
  }

  async registerDeviceToken(
    userId: string,
    token: string,
    platform: string,
  ): Promise<void> {
    try {
      // Check if token already exists for this user
      const existingToken = await this.prisma.deviceToken.findFirst({
        where: {
          userId,
          token,
        },
      });

      if (existingToken) {
        this.logger.log(`Device token already registered for user: ${userId}`);
        return;
      }

      // Create new device token
      await this.prisma.deviceToken.create({
        data: {
          userId,
          token,
          platform,
        },
      });

      this.logger.log(`Registered new device token for user: ${userId}`);
    } catch (error) {
      this.logger.error(`Error registering device token: ${error}`);
      throw error;
    }
  }

  async removeDeviceToken(userId: string, token: string): Promise<void> {
    try {
      await this.prisma.deviceToken.deleteMany({
        where: {
          userId,
          token,
        },
      });

      this.logger.log(`Removed device token for user: ${userId}`);
    } catch (error) {
      this.logger.error(`Error removing device token: ${error}`);
      throw error;
    }
  }

  async getDeviceTokens(userId: string): Promise<string[]> {
    try {
      const deviceTokens = await this.prisma.deviceToken.findMany({
        where: { userId },
        select: { token: true },
      });

      return deviceTokens.map((dt) => dt.token);
    } catch (error) {
      this.logger.error(`Error getting device tokens: ${error}`);
      throw error;
    }
  }
}
