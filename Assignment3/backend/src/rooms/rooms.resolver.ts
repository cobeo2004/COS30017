import { Resolver, Query, Mutation, Args } from '@nestjs/graphql';
import { CurrentUser } from '../decorators/current-user.decorator';
import { User } from '../users/entities/user.entity';
import { Room } from './entities/room.entity';
import { RoomWithMembership } from './entities/room-with-membership.entity';
import { RoomsService } from './rooms.service';
import { CreateRoomInput } from './dto/create-room.input';
import { JoinRoomInput } from './dto/join-room.input';

@Resolver(() => Room)
export class RoomsResolver {
  constructor(private readonly roomsService: RoomsService) {}

  @Query(() => [RoomWithMembership], { name: 'rooms' })
  async rooms(@CurrentUser() user: User): Promise<RoomWithMembership[]> {
    return await this.roomsService.findAll(user.id);
  }

  @Query(() => [Room], { name: 'myRooms' })
  async myRooms(@CurrentUser() user: User): Promise<Room[]> {
    return await this.roomsService.findMyRooms(user.id);
  }

  @Query(() => Room, { name: 'room' })
  async room(@CurrentUser() user: User, @Args('id') id: string): Promise<Room> {
    return await this.roomsService.findOne(id, user.id);
  }

  @Mutation(() => Room, { name: 'createRoom' })
  async createRoom(
    @CurrentUser() user: User,
    @Args('input') input: CreateRoomInput,
  ): Promise<Room> {
    return await this.roomsService.create(user.id, input);
  }

  @Mutation(() => Boolean, { name: 'joinRoom' })
  async joinRoom(
    @CurrentUser() user: User,
    @Args('input') input: JoinRoomInput,
  ): Promise<boolean> {
    await this.roomsService.join(user.id, input.roomId);
    return true;
  }

  @Mutation(() => Boolean, { name: 'leaveRoom' })
  async leaveRoom(
    @CurrentUser() user: User,
    @Args('roomId') roomId: string,
  ): Promise<boolean> {
    await this.roomsService.leave(user.id, roomId);
    return true;
  }

  @Mutation(() => Boolean, { name: 'deleteRoom' })
  async deleteRoom(
    @CurrentUser() user: User,
    @Args('roomId') roomId: string,
  ): Promise<boolean> {
    await this.roomsService.delete(user.id, roomId);
    return true;
  }
}
