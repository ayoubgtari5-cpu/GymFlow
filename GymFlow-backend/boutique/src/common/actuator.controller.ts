import { Controller, Get, HttpCode, Post } from '@nestjs/common';
import { ApiExcludeController } from '@nestjs/swagger';
import { Public } from '../security/roles.decorator';
import { appConfig } from '../config/config-server';

/**
 * Equivalents des endpoints Spring :
 *  - GET  /welcome           : message lu dans le Config Server (welcome.message)
 *  - GET  /actuator/health   : sante du service (utilise par Eureka)
 *  - POST /actuator/refresh  : recharge la configuration sans redemarrer (comme @RefreshScope)
 */
@ApiExcludeController()
@Public()
@Controller()
export class ActuatorController {
  @Get('welcome')
  welcome(): string {
    return appConfig.get('welcome.message');
  }

  @Get('actuator/health')
  health() {
    return { status: 'UP' };
  }

  @Post('actuator/refresh')
  @HttpCode(200)
  refresh(): Promise<string[]> {
    return appConfig.charger();
  }
}
