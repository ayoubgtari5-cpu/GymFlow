import { SetMetadata } from '@nestjs/common';

export type Role = 'admin' | 'coach' | 'membre';
export const ROLES_KEY = 'roles';
export const PUBLIC_KEY = 'public';

/** Equivalent de @PreAuthorize("hasAnyRole(...)") des services Spring */
export const Roles = (...roles: Role[]) => SetMetadata(ROLES_KEY, roles);

/** Route ouverte sans jeton (comme permitAll() : /welcome, /actuator, Swagger) */
export const Public = () => SetMetadata(PUBLIC_KEY, true);

/** Utilisateur lu dans le jeton JWT */
export interface Utilisateur {
  username: string;
  roles: Role[];
}
