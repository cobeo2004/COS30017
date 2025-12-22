import { Resolver, Query, Mutation, Args } from '@nestjs/graphql';
import { Inject } from '@nestjs/common';
import { StorageService } from 'src/providers/storage.provider';
import { UploadOutput } from './entities/upload-output.entity';

@Resolver()
export class StorageResolver {
  constructor(
    @Inject('StorageClient') private readonly storageService: StorageService,
  ) {}

  @Mutation(() => UploadOutput, { name: 'getUploadUrl' })
  async getUploadUrl(
    @Args('fileName') fileName: string,
  ): Promise<UploadOutput> {
    return await this.storageService.getUploadUrl(fileName);
  }

  @Query(() => String, { name: 'getImageUrl' })
  async getImageUrl(@Args('fileKey') fileKey: string): Promise<string> {
    return await this.storageService.getDownloadUrl(fileKey);
  }
}
