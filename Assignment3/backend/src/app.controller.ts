import { Controller, Get } from '@nestjs/common';
import { AppService } from './app.service';
import { AllowPublicAccess } from './decorators/public.decorator';

@Controller()
@AllowPublicAccess()
export class AppController {
  constructor(private readonly appService: AppService) {}

  @Get()
  getHello(): string {
    return this.appService.getHello();
  }
}
