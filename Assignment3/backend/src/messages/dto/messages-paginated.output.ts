import { Field, ObjectType, Int } from '@nestjs/graphql';
import { Message } from '../entities/message.entity';

@ObjectType()
export class MessagesPaginated {
  @Field(() => [Message])
  messages: Message[];

  @Field(() => Int)
  total: number;

  @Field(() => Int)
  limit: number;

  @Field(() => Int)
  offset: number;

  @Field(() => Boolean)
  hasMore: boolean;
}
