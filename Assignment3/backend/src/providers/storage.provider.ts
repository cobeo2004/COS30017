import { Logger, Provider } from '@nestjs/common';
import {
  S3Client,
  PutObjectCommand,
  GetObjectCommand,
  DeleteObjectCommand,
  ListObjectsCommand,
} from '@aws-sdk/client-s3';
import { getSignedUrl } from '@aws-sdk/s3-request-presigner';
import * as path from 'path';
import * as mime from 'mime-types';
import { ConfigService } from '@nestjs/config';

export class StorageService {
  private readonly s3: S3Client;
  private readonly bucketName: string;
  private readonly logger = new Logger(StorageService.name);

  constructor(private readonly configService: ConfigService) {
    const endpoint = this.configService.get<string>('CLOUDFLARE_R2_ENDPOINT');
    const accessKeyId = this.configService.get<string>(
      'CLOUDFLARE_R2_ACCESS_KEY',
    );
    const secretAccessKey = this.configService.get<string>(
      'CLOUDFLARE_R2_SECRET_KEY',
    );
    const bucketName = this.configService.get<string>(
      'CLOUDFLARE_R2_BUCKET_NAME',
    );
    if (!endpoint || !accessKeyId || !secretAccessKey || !bucketName) {
      throw new Error(
        'CLOUDFLARE_R2_ENDPOINT, CLOUDFLARE_R2_ACCESS_KEY, CLOUDFLARE_R2_SECRET_KEY, and CLOUDFLARE_R2_BUCKET_NAME must be set',
      );
    }
    this.s3 = new S3Client({
      endpoint: endpoint,
      credentials: {
        accessKeyId: accessKeyId,
        secretAccessKey: secretAccessKey,
      },
      region: 'auto',
    });
    this.bucketName = bucketName;
    void this.testConnection();
  }

  private async testConnection(): Promise<void> {
    const command = new ListObjectsCommand({
      Bucket: this.bucketName,
      MaxKeys: 1,
    });
    const resp = await this.s3.send(command);
    if (resp.Contents?.length === 0) {
      throw new Error('No objects found');
    }
    this.logger.log('Connection to Cloudflare R2 successful');
  }

  /**
   * Generate a pre-signed URL for uploading an image
   */
  async getUploadUrl(
    fileKey: string,
  ): Promise<{ fileKey: string; uploadUrl: string }> {
    const fileExt = path.extname(fileKey);
    const fileName =
      fileKey.replace(fileExt, '').toLowerCase().split(' ').join('-') +
      Date.now() +
      fileExt;
    const contentType = mime.lookup(fileExt) || 'application/octet-stream';

    // Generate the PutObjectCommand for the file
    const command = new PutObjectCommand({
      Bucket: this.bucketName,
      Key: fileName,
      ContentType: contentType,
    });

    // Generate and return the pre-signed URL
    return {
      fileKey: fileName,
      uploadUrl: await getSignedUrl(this.s3, command, { expiresIn: 3600 }),
    };
  }

  /**
   * Generate a pre-signed URL for fetching an image
   */
  async getDownloadUrl(fileKey: string): Promise<string> {
    const command = new GetObjectCommand({
      Bucket: this.bucketName,
      Key: fileKey,
    });

    return await getSignedUrl(this.s3, command, { expiresIn: 3600 });
  }

  /**
   * Generate a pre-signed URL for deleting an image
   */
  async getDeleteUrl(fileKey: string): Promise<string> {
    const command = new DeleteObjectCommand({
      Bucket: this.bucketName,
      Key: fileKey,
    });

    return await getSignedUrl(this.s3, command);
  }
}

export const storageProvider: Provider = {
  provide: 'StorageClient',
  useFactory: (configService: ConfigService) => {
    return new StorageService(configService);
  },
  inject: [ConfigService],
};
