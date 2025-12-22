import { Field, GraphQLISODateTime, ObjectType } from '@nestjs/graphql';
import { User } from '../../users/entities/user.entity';
import { Room } from './room.entity';

@ObjectType()
export class RoomMember {
  @Field(() => String)
  id: string;

  @Field(() => String)
  userId: string;

  @Field(() => String)
  roomId: string;

  @Field(() => GraphQLISODateTime)
  joinedAt: Date;

  @Field(() => User)
  user: User;

  @Field(() => Room)
  room: Room;
}
