import { CanActivate, ExecutionContext, ForbiddenException, Injectable } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { AuthGuard } from '@nestjs/passport';
import { appConfig } from '../config/config-server';
import { PUBLIC_KEY, ROLES_KEY, Role, Utilisateur } from './roles.decorator';

/** 1er controle : jeton JWT obligatoire (sauf routes @Public, ou securite desactivee pour les tests). */
@Injectable()
export class JwtAuthGuard extends AuthGuard('jwt') {
  constructor(private readonly reflector: Reflector) {
    super();
  }

  canActivate(context: ExecutionContext) {
    const isPublic = this.reflector.getAllAndOverride<boolean>(PUBLIC_KEY, [context.getHandler(), context.getClass()]);
    if (isPublic) return true;
    if (!appConfig.getBoolean('gymflow.security.enabled')) {
      // gymflow.security.enabled=false : utilisateur de test (comme SecurityConfig "Desactivee")
      context.switchToHttp().getRequest().user = { username: 'admin-test', roles: ['admin'] } as Utilisateur;
      return true;
    }
    return super.canActivate(context);
  }
}

/** 2e controle : role requis par @Roles(...) (sinon 403). */
@Injectable()
export class RolesGuard implements CanActivate {
  constructor(private readonly reflector: Reflector) {}

  canActivate(context: ExecutionContext): boolean {
    const requis = this.reflector.getAllAndOverride<Role[]>(ROLES_KEY, [context.getHandler(), context.getClass()]);
    if (!requis || requis.length === 0) return true;
    const user: Utilisateur | undefined = context.switchToHttp().getRequest().user;
    if (user && requis.some((r) => user.roles.includes(r))) return true;
    throw new ForbiddenException(`Acces refuse : role requis ${requis.join(' ou ')}`);
  }
}
