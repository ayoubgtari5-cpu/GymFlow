import { createParamDecorator, ExecutionContext } from '@nestjs/common';
import { Utilisateur } from './roles.decorator';

/** Injecte l'utilisateur du jeton JWT dans un parametre de controleur */
export const CurrentUser = createParamDecorator(
  (_data: unknown, ctx: ExecutionContext): Utilisateur => ctx.switchToHttp().getRequest().user,
);
