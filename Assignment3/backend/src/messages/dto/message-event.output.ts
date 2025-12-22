import { Field, ObjectType } from '@nestjs/graphql';
import { Message } from '../entities/message.entity';
import { MessageEvents } from '../types/message-events';

@ObjectType()
export class MessageEvent {
  @Field(() => String)
  action: MessageEvents;

  @Field(() => Message)
  message: Message;

  @Field(() => String)
  roomId: string;
}
