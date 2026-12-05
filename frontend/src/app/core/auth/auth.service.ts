import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { CONFIG } from '../config';

export type Rol = 'solicitante' | 'agente';

/**
 * SCRUM-40: inicio de sesión con Keycloak.
 * Guarda quién está autenticado y con qué roles, y entrega el token
 * para que el interceptor lo pegue en cada llamada a la API.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak({
    url: CONFIG.keycloak.url,
    realm: CONFIG.keycloak.realm,
    clientId: CONFIG.keycloak.clientId,
  });

  /** Nombre del usuario autenticado, o null si no hay sesión. */
  readonly usuario = signal<string | null>(null);

  /** Roles del proyecto que tiene el usuario (solicitante y/o agente). */
  readonly roles = signal<Rol[]>([]);

  /**
   * Se llama una vez al arrancar la aplicación (ver app.config.ts).
   * check-sso: si ya hay sesión en Keycloak la toma; si no, deja entrar sin sesión.
   */
  async iniciar(): Promise<void> {
    try {
      await this.keycloak.init({
        onLoad: 'check-sso',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      });
      this.actualizarDatos();
    } catch (error) {
      // Si Keycloak no está levantado, la app abre igual pero sin sesión
      console.error('No se pudo conectar con Keycloak', error);
    }
  }

  estaAutenticado(): boolean {
    return this.keycloak.authenticated === true;
  }

  tieneRol(rol: Rol): boolean {
    return this.roles().includes(rol);
  }

  /** Lleva a la pantalla de login de Keycloak y vuelve a la página indicada. */
  iniciarSesion(volverA: string = window.location.href): Promise<void> {
    return this.keycloak.login({ redirectUri: volverA });
  }

  cerrarSesion(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin + '/' });
  }

  /** Token vigente. Si le quedan menos de 30 s, lo renueva antes de devolverlo. */
  async token(): Promise<string | null> {
    if (!this.estaAutenticado()) {
      return null;
    }
    try {
      await this.keycloak.updateToken(30);
      return this.keycloak.token ?? null;
    } catch {
      // La sesión expiró: se pide iniciar sesión de nuevo
      await this.iniciarSesion();
      return null;
    }
  }

  private actualizarDatos(): void {
    if (!this.estaAutenticado()) {
      this.usuario.set(null);
      this.roles.set([]);
      return;
    }
    const datos = this.keycloak.tokenParsed;
    this.usuario.set(datos?.['preferred_username'] ?? null);

    const rolesDelToken = this.keycloak.realmAccess?.roles ?? [];
    const rolesDelProyecto: Rol[] = [];
    if (rolesDelToken.includes('solicitante')) {
      rolesDelProyecto.push('solicitante');
    }
    if (rolesDelToken.includes('agente')) {
      rolesDelProyecto.push('agente');
    }
    this.roles.set(rolesDelProyecto);
  }
}
