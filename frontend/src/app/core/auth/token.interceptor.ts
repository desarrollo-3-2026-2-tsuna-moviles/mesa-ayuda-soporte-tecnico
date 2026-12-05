import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { CONFIG } from '../config';
import { AuthService } from './auth.service';

/**
 * SCRUM-40: agrega "Authorization: Bearer <token>" a las peticiones
 * hacia tiquetes-service y plazos-service. A otras direcciones no se
 * les manda el token.
 */
export const tokenInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const esNuestraApi = CONFIG.apis.some((api) => peticion.url.startsWith(api));
  if (!esNuestraApi) {
    return siguiente(peticion);
  }

  const auth = inject(AuthService);
  return from(auth.token()).pipe(
    switchMap((token) => {
      if (!token) {
        return siguiente(peticion);
      }
      const conToken = peticion.clone({
        setHeaders: { Authorization: `Bearer ${token}` },
      });
      return siguiente(conToken);
    }),
  );
};
