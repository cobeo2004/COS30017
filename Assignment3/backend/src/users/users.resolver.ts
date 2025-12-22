import { Resolver, Query, Mutation, Args } from '@nestjs/graphql';
import { CurrentUser } from '../decorators/current-user.decorator';
import { User } from './entities/user.entity';
import { UsersService } from './users.service';
import { UpdateProfileInput } from './dto/update-profile.input';
import { RegisterDeviceTokenInput } from './dto/register-device-token.input';

@Resolver(() => User)
export class UsersResolver {
  constructor(private readonly usersService: UsersService) {}

  @Query(() => User, { name: 'me' })
  getMe(@CurrentUser() user: User): User {
    return user;
  }

  @Mutation(() => User, { name: 'updateProfile' })
  async updateProfile(
    @CurrentUser() user: User,
    @Args('input') input: UpdateProfileInput,
  ): Promise<User> {
    return await this.usersService.updateProfile(user.id, input);
  }

  @Mutation(() => Boolean, { name: 'registerDeviceToken' })
  async registerDeviceToken(
    @CurrentUser() user: User,
    @Args('input') input: RegisterDeviceTokenInput,
  ): Promise<boolean> {
    await this.usersService.registerDeviceToken(
      user.id,
      input.token,
      input.platform,
    );
    return true;
  }
}
