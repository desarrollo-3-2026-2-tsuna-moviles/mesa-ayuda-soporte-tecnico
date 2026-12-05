import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Rol } from './auth.service';

/**
 * SCRUM-40: guarda de ruta por rol.
 * Se usa así en app.routes.ts:  canActivate: [rolGuard], data: { rol: 'agente' }
 * - Sin sesión: manda al login de Keycloak.
 * - Con sesión pero sin el rol: manda a /sin-permiso.
 */
export const rolGuard: CanActivateFn = async (ruta, estado) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const rolRequerido = ruta.data['rol'] as Rol;

  if (!auth.estaAutenticado()) {
    await auth.iniciarSesion(window.location.origin + estado.url);
    return false;
  }

  if (!auth.tieneRol(rolRequerido)) {
    return router.parseUrl('/sin-permiso');
  }

  return true;
};
