import { Module } from '@nestjs/common';
import { StorageResolver } from './storage.resolver';
import { storageProvider } from 'src/providers/storage.provider';

@Module({
  imports: [],
  providers: [StorageResolver, storageProvider],
  exports: [],
})
export class StorageModule {}
