import { Module } from '@nestjs/common';
import { MessagesService } from './messages.service';
import { MessagesResolver } from './messages.resolver';
import { PrismaModule } from '../prisma/prisma.module';
import { RoomsModule } from '../rooms/rooms.module';
import { NotificationsModule } from '../notifications/notifications.module';
import { PubSub } from 'graphql-subscriptions';

@Module({
  imports: [PrismaModule, RoomsModule, NotificationsModule],
  providers: [
    MessagesService,
    MessagesResolver,
    { provide: 'PUB_SUB', useClass: PubSub },
  ],
  exports: [MessagesService],
})
export class MessagesModule {}
