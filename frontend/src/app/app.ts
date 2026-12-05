import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';

/** SCRUM-39: layout general. SCRUM-40: muestra la sesión y el menú según el rol. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly anio = new Date().getFullYear();

  iniciarSesion(): void {
    this.auth.iniciarSesion();
  }

  cerrarSesion(): void {
    this.auth.cerrarSesion();
  }
}
