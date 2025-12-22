import { Field, GraphQLISODateTime, ObjectType } from '@nestjs/graphql';
import { User } from '../../users/entities/user.entity';

@ObjectType()
export class Message {
  @Field(() => String)
  id: string;

  @Field(() => String, { nullable: true })
  content?: string | null;

  @Field(() => String, { nullable: true })
  imageUrl?: string | null;

  @Field(() => String)
  authorId: string;

  @Field(() => String)
  roomId: string;

  @Field(() => String, { nullable: true })
  replyToId?: string | null;

  @Field(() => GraphQLISODateTime)
  createdAt: Date;

  @Field(() => User)
  author: User;

  @Field(() => Message, { nullable: true })
  replyTo?: Message | null;
}
