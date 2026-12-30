import { ApplicationConfig, provideBrowserGlobalErrorListeners, provideZoneChangeDetection } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  provideKeycloak, createInterceptorCondition, IncludeBearerTokenCondition,
  INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG, includeBearerTokenInterceptor,
  withAutoRefreshToken, AutoRefreshTokenService, UserActivityService,
} from 'keycloak-angular';
import { routes } from './app.routes';
import { APP_CONFIG } from './core/config';
import { errorInterceptor } from './core/error.interceptor';

/** Le jeton Keycloak est ajoute uniquement aux appels vers la Gateway (et /welcome des services). */
const gatewayCondition = createInterceptorCondition<IncludeBearerTokenCondition>({
  urlPattern: /^http:\/\/localhost:80(8[1-7])(\/.*)?$/i,
  bearerPrefix: 'Bearer',
});

export const appConfig: ApplicationConfig = {
  providers: [
    // 1) Connexion Keycloak : redirection vers la page de login si l'utilisateur n'est pas connecte
    provideKeycloak({
      config: APP_CONFIG.keycloak,
      initOptions: {
        onLoad: 'login-required',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      },
      features: [withAutoRefreshToken({ onInactivityTimeout: 'logout', sessionTimeout: 30 * 60 * 1000 })],
      providers: [AutoRefreshTokenService, UserActivityService],
    }),
    { provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG, useValue: [gatewayCondition] },
    // 2) HTTP : ajout du "Authorization: Bearer <jeton>" + messages d'erreur
    provideHttpClient(withInterceptors([includeBearerTokenInterceptor, errorInterceptor])),
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding()),
  ],
};
