import { Module } from '@nestjs/common';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { GraphQLModule } from '@nestjs/graphql';
import { ApolloDriver, ApolloDriverConfig } from '@nestjs/apollo';
import { ApolloServerPluginLandingPageLocalDefault } from '@apollo/server/plugin/landingPage/default';
import { ThrottlerModule } from '@nestjs/throttler';
import { APP_GUARD } from '@nestjs/core';
import { GqlThrottlerGuard } from './gql-throttler/gql-throttler.guard';
import { clerkClientProvider } from './providers/clerk-client.provider';
import { ConfigModule, ConfigService } from '@nestjs/config';
import { ClerkAuthModule } from './clerk-auth/clerk-auth.module';
import { ClerkAuthGuard } from './clerk-auth/clerk-auth.guard';
import { UsersModule } from './users/users.module';
import { RoomsModule } from './rooms/rooms.module';
import { MessagesModule } from './messages/messages.module';
import { StorageModule } from './storage/storage.module';
import { NotificationsModule } from './notifications/notifications.module';
import { storageProvider } from './providers/storage.provider';
import { firebaseProvider } from './providers/firebase.provider';
import { join } from 'node:path';

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
    }),
    ThrottlerModule.forRoot({
      throttlers: [
        {
          ttl: 30000,
          limit: 30,
        },
      ],
    }),

    GraphQLModule.forRootAsync<ApolloDriverConfig>({
      useFactory: (configService: ConfigService) => ({
        autoSchemaFile:
          configService.get('NODE_ENV') !== 'production'
            ? join(
                process.cwd(),
                '../mobile/app/src/main/graphql/schema.graphqls',
              )
            : true,
        debug: configService.get('NODE_ENV') !== 'production',
        tracing: configService.get('NODE_ENV') !== 'production',
        playground: false,
        sortSchema: true,
        cors: {
          origin:
            configService.get('NODE_ENV') === 'production'
              ? (configService.get('CORS_ORIGIN') as string).includes(',')
                ? (configService.get('CORS_ORIGIN') as string).split(',')
                : [configService.get('CORS_ORIGIN') as string]
              : ['*'],
          credentials: true,
        },
        // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
        context: ({ req, res }) => ({ req, res }),
        subscriptions: {
          'graphql-ws': true,
        },

        plugins: [ApolloServerPluginLandingPageLocalDefault()],
      }),
      inject: [ConfigService],
      driver: ApolloDriver,
    }),
    // HelloModule,
    ClerkAuthModule,
    UsersModule,
    RoomsModule,
    MessagesModule,
    StorageModule,
    NotificationsModule,
  ],
  controllers: [AppController],
  providers: [
    AppService,
    {
      provide: APP_GUARD,
      useClass: GqlThrottlerGuard,
    },
    {
      provide: APP_GUARD,
      useClass: ClerkAuthGuard,
    },
    clerkClientProvider,
    storageProvider,
    firebaseProvider,
  ],
})
export class AppModule {}
