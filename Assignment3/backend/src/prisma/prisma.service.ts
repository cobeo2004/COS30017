import {
  Injectable,
  Logger,
  OnModuleDestroy,
  OnModuleInit,
} from '@nestjs/common';
import { PrismaClient } from 'generated/prisma';

@Injectable()
export class PrismaService
  extends PrismaClient
  implements OnModuleInit, OnModuleDestroy
{
  private readonly logger = new Logger(PrismaService.name);
  constructor() {
    super({ log: ['query', 'info', 'warn', 'error'] });
  }

  async onModuleInit() {
    this.logger.log('Connecting to database');
    try {
      await this.$connect();
      this.logger.log('Connected to database');
      await this.$queryRaw`PRAGMA journal_mode = "WAL";`;
      this.logger.log('Journal mode set to WAL');
    } catch (error) {
      this.logger.error('Error connecting to database', error);
      throw error;
    }
  }

  async onModuleDestroy() {
    await this.$disconnect();
  }
}
