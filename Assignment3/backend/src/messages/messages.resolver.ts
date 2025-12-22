import {
  Resolver,
  Query,
  Mutation,
  Args,
  Subscription,
  Int,
} from '@nestjs/graphql';
import { MessagesService } from './messages.service';
import { Message } from './entities/message.entity';
import { MessagesPaginated } from './dto/messages-paginated.output';
import { CreateMessageInput } from './dto/create-message.input';
import { DeleteMessageInput } from './dto/delete-message.input';
import { MessageEvent } from './dto/message-event.output';
import { CurrentUser } from '../decorators/current-user.decorator';
import { User } from '../users/entities/user.entity';
import { PubSub } from 'graphql-subscriptions';
import { Inject } from '@nestjs/common';
import { SkipThrottle } from '@nestjs/throttler';

@Resolver(() => Message)
export class MessagesResolver {
  constructor(
    private readonly messagesService: MessagesService,
    @Inject('PUB_SUB') private readonly pubSub: PubSub,
  ) {}

  @Query(() => MessagesPaginated, { name: 'messages' })
  async getMessages(
    @CurrentUser() user: User,
    @Args('roomId', { type: () => String }) roomId: string,
    @Args('limit', { type: () => Int, defaultValue: 50 }) limit: number,
    @Args('offset', { type: () => Int, defaultValue: 0 }) offset: number,
  ): Promise<MessagesPaginated> {
    return this.messagesService.findByRoom(roomId, user.id, limit, offset);
  }

  @Mutation(() => Message, { name: 'sendMessage' })
  async sendMessage(
    @CurrentUser() user: User,
    @Args('input') input: CreateMessageInput,
  ): Promise<Message> {
    return this.messagesService.create(user.id, input);
  }

  @Mutation(() => Message, { name: 'deleteMessage' })
  async deleteMessage(
    @CurrentUser() user: User,
    @Args('input') input: DeleteMessageInput,
  ): Promise<Message> {
    return this.messagesService.delete(user.id, input);
  }

  @SkipThrottle()
  @Subscription(() => MessageEvent, {
    name: 'messageEvent',
    filter: (
      payload: { messageEvent: MessageEvent },
      variables: { roomId: string },
    ) => {
      // Only send events for the specific room
      return payload.messageEvent.roomId === variables.roomId;
    },
  })
  messageEvent(
    @Args('roomId', { type: () => String }) roomId: string,
  ): AsyncIterator<MessageEvent> {
    return this.pubSub.asyncIterableIterator(`MESSAGE_EVENT_${roomId}`);
  }
}
