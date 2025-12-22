import { User } from '@clerk/backend';
import { createParamDecorator, ExecutionContext } from '@nestjs/common';
import { GqlExecutionContext } from '@nestjs/graphql';
import { Request } from 'express';

export const CurrentUser = createParamDecorator(
  (_: unknown, context: ExecutionContext): User => {
    const gqlContext = GqlExecutionContext.create(context);
    const ctx = gqlContext.getContext<{ req: Request & { user: User } }>();
    return ctx.req.user;
  },
);
