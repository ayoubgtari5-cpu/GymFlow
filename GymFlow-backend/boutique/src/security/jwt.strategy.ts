import { Injectable } from '@nestjs/common';
import { PassportStrategy } from '@nestjs/passport';
import { ExtractJwt, Strategy } from 'passport-jwt';
import { passportJwtSecret } from 'jwks-rsa';
import { appConfig } from '../config/config-server';
import { Role, Utilisateur } from './roles.decorator';

/**
 * Resource server OAuth2 : verifie le jeton JWT emis par Keycloak
 * (signature avec les cles publiques du realm, emetteur, expiration).
 * Comme les services Spring, on lit realm_access.roles et resource_access.apiGateway.roles.
 */
@Injectable()
export class JwtStrategy extends PassportStrategy(Strategy, 'jwt') {
  constructor() {
    const issuer = appConfig.get('spring.security.oauth2.resourceserver.jwt.issuer-uri');
    // Dans Docker, localhost:8180 n'est pas joignable depuis le conteneur :
    // KEYCLOAK_JWKS_URI permet de lire les cles sur http://keycloak:8180 (l'emetteur reste localhost:8180)
    const jwksUri = process.env.KEYCLOAK_JWKS_URI || `${issuer}/protocol/openid-connect/certs`;
    super({
      jwtFromRequest: ExtractJwt.fromAuthHeaderAsBearerToken(),
      issuer,
      algorithms: ['RS256'],
      secretOrKeyProvider: passportJwtSecret({
        jwksUri,
        cache: true,
        rateLimit: true,
      }),
    });
  }

  validate(payload: any): Utilisateur {
    const roles: string[] = [
      ...(payload?.realm_access?.roles ?? []),
      ...(payload?.resource_access?.apiGateway?.roles ?? []),
    ];
    return {
      username: payload?.preferred_username ?? payload?.sub,
      roles: (['admin', 'coach', 'membre'] as Role[]).filter((r) => roles.includes(r)),
    };
  }
}
