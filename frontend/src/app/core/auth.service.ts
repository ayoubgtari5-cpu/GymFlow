import { Injectable, inject } from '@angular/core';
import Keycloak from 'keycloak-js';
import { Role } from './model';

/** Infos de l'utilisateur connecte, lues dans le jeton JWT de Keycloak. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = inject(Keycloak);

  get username(): string {
    return (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? '';
  }

  get fullName(): string {
    const t = this.keycloak.tokenParsed as any;
    return t?.name || t?.preferred_username || '';
  }

  /** Roles du realm (realm_access.roles) + roles du client apiGateway, comme dans la Gateway. */
  get roles(): Role[] {
    const t = this.keycloak.tokenParsed as any;
    const all: string[] = [
      ...(t?.realm_access?.roles ?? []),
      ...(t?.resource_access?.apiGateway?.roles ?? []),
    ];
    return (['admin', 'coach', 'membre'] as Role[]).filter((r) => all.includes(r));
  }

  hasAnyRole(roles?: Role[]): boolean {
    if (!roles || roles.length === 0) return true;
    return roles.some((r) => this.roles.includes(r));
  }

  get mainRole(): Role | '' {
    return this.roles[0] ?? '';
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
