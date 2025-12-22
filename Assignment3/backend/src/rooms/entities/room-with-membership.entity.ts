import { Field, Int, ObjectType } from '@nestjs/graphql';
import { Room } from './room.entity';

@ObjectType()
export class RoomWithMembership extends Room {
  @Field(() => Boolean)
  isMember: boolean;

  @Field(() => Int)
  memberCount: number;
}
