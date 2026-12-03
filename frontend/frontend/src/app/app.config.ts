import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
  provideZoneChangeDetection,
} from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { AuthService } from './core/auth/auth.service';
import { tokenInterceptor } from './core/auth/token.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    // SCRUM-40: todas las peticiones HTTP pasan por el interceptor del token
    provideHttpClient(withInterceptors([tokenInterceptor])),
    // SCRUM-40: antes de mostrar la app se revisa si hay sesión en Keycloak
    provideAppInitializer(() => inject(AuthService).iniciar()),
  ],
};
