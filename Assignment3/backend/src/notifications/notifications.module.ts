import { Module } from '@nestjs/common';
import { NotificationsService } from './notifications.service';
import { firebaseProvider } from 'src/providers/firebase.provider';
import { PrismaModule } from 'src/prisma/prisma.module';

@Module({
  imports: [PrismaModule],
  providers: [NotificationsService, firebaseProvider],
  exports: [NotificationsService],
})
export class NotificationsModule {}
