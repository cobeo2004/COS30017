import { Module } from '@nestjs/common';
import { ClerkAuthStrategy } from './clerk-auth.strategy';
import { PassportModule } from '@nestjs/passport';
import { ConfigModule } from '@nestjs/config';
import { clerkClientProvider } from 'src/providers/clerk-client.provider';
import { UsersModule } from '../users/users.module';

@Module({
  imports: [PassportModule, ConfigModule, UsersModule],
  providers: [ClerkAuthStrategy, clerkClientProvider],
  exports: [PassportModule],
})
export class ClerkAuthModule {}
