import { Field, ObjectType } from '@nestjs/graphql';

@ObjectType()
export class UploadOutput {
  @Field(() => String)
  fileKey: string;

  @Field(() => String)
  uploadUrl: string;
}
