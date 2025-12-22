import { Field, InputType } from '@nestjs/graphql';
import { IsString } from 'class-validator';

@InputType()
export class DeleteMessageInput {
  @Field(() => String)
  @IsString()
  messageId: string;
}
