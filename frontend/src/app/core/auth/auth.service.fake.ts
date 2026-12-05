import { signal } from '@angular/core';
import { Rol } from './auth.service';

/** Reemplazo de AuthService para las pruebas: no se conecta a Keycloak. */
export class AuthServiceFalso {
  readonly usuario = signal<string | null>(null);
  readonly roles = signal<Rol[]>([]);
  tokenActual: string | null = null;
  pidioLogin = false;

  conSesion(usuario: string, roles: Rol[], token = 'token-de-prueba'): AuthServiceFalso {
    this.usuario.set(usuario);
    this.roles.set(roles);
    this.tokenActual = token;
    return this;
  }

  estaAutenticado(): boolean {
    return this.usuario() !== null;
  }

  tieneRol(rol: Rol): boolean {
    return this.roles().includes(rol);
  }

  async iniciar(): Promise<void> {}

  async iniciarSesion(): Promise<void> {
    this.pidioLogin = true;
  }

  async cerrarSesion(): Promise<void> {}

  async token(): Promise<string | null> {
    return this.tokenActual;
  }
}
