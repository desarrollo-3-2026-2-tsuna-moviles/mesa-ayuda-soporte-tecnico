import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { CONFIG } from '../../core/config';

interface Sesion {
  usuario: string;
  roles: string[];
}

/** SCRUM-39: página de inicio. SCRUM-40: permite probar que la API recibe el token. */
@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  templateUrl: './inicio.html',
})
export class Inicio {
  protected readonly auth = inject(AuthService);
  private readonly http = inject(HttpClient);

  protected readonly respuestaApi = signal<string | null>(null);

  /** Llama a GET /api/sesion de tiquetes-service; el interceptor pega el token. */
  probarApi(): void {
    this.respuestaApi.set('Consultando...');
    this.http.get<Sesion>(CONFIG.apis[0] + '/api/sesion').subscribe({
      next: (sesion) => this.respuestaApi.set(`La API te reconoce como ${sesion.usuario} con ${sesion.roles.join(', ')}`),
      error: (error) => this.respuestaApi.set(`La API respondió con error ${error.status}`),
    });
  }
}
