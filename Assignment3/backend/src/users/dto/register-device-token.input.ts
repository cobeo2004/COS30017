import { Field, InputType } from '@nestjs/graphql';
import { IsIn, IsString } from 'class-validator';

@InputType()
export class RegisterDeviceTokenInput {
  @Field(() => String)
  @IsString()
  token: string;

  @Field(() => String)
  @IsString()
  @IsIn(['android', 'ios'])
  platform: string;
}
