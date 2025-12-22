import { registerEnumType } from '@nestjs/graphql';

export enum MessageEvents {
  MESSAGE_ADDED = 'MESSAGE_ADDED',
  MESSAGE_UPDATED = 'MESSAGE_UPDATED',
  MESSAGE_DELETED = 'MESSAGE_DELETED',
  MESSAGE_REPLIED = 'MESSAGE_REPLIED',
}

registerEnumType(MessageEvents, {
  name: 'MessageEvents',
  description: 'The type of message event',
});
