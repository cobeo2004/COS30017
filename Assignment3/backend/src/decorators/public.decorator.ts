import { SetMetadata } from '@nestjs/common';

export const IS_PUBLIC_KEY = 'clerk__isPublic';
export const AllowPublicAccess = () => SetMetadata(IS_PUBLIC_KEY, true);
