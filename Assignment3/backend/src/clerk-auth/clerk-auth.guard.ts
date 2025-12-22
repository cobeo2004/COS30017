import { CanActivate, ExecutionContext, Injectable } from '@nestjs/common';
import { GqlExecutionContext } from '@nestjs/graphql';
import { Reflector } from '@nestjs/core';
import { AuthGuard } from '@nestjs/passport';
import { Request } from 'express';
import { IS_PUBLIC_KEY } from 'src/decorators/public.decorator';
import { IncomingMessage } from 'http';

interface WebSocketRequest {
  extra: {
    socket: WebSocket;
    request: IncomingMessage & { headers: Record<string, string> };
  };
  connectionParams?: Record<string, any>;
}

@Injectable()
export class ClerkAuthGuard extends AuthGuard('clerk') implements CanActivate {
  constructor(private readonly reflector: Reflector) {
    super();
  }

  canActivate(context: ExecutionContext) {
    const isPublic = this.reflector.getAllAndOverride<boolean>(IS_PUBLIC_KEY, [
      context.getHandler(),
      context.getClass(),
    ]);

    if (isPublic) {
      return true;
    }

    return super.canActivate(context);
  }

  getRequest(context: ExecutionContext): Request {
    // Check if this is a GraphQL request
    if (context.getType<string>() === 'graphql') {
      const gqlContext = GqlExecutionContext.create(context);
      const ctx = gqlContext.getContext<{
        req: Request | WebSocketRequest;
      }>();

      console.log('GQL CONTEXT REQ HEADERS:', ctx.req);

      // Handle GraphQL WebSocket subscriptions
      if ('extra' in ctx.req) {
        const wsReq = ctx.req as unknown as WebSocketRequest;
        if (wsReq.connectionParams) {
          // Find authorization header with case-insensitive matching
          const authKey = Object.keys(wsReq.connectionParams).find(
            (key) => key.toLowerCase() === 'authorization',
          );

          if (authKey && wsReq.connectionParams[authKey]) {
            wsReq.extra.request.headers.authorization = wsReq.connectionParams[
              authKey
            ] as string;
          }
        }

        return wsReq.extra.request as Request;
      }

      // Handle regular GraphQL HTTP requests
      return ctx.req;
    }
    // Otherwise, it's an HTTP request
    return context.switchToHttp().getRequest<Request>();
  }
}
