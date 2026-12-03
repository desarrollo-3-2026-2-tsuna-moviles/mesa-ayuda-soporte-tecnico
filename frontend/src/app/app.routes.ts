import { Routes } from '@angular/router';
import { Inicio } from './paginas/inicio/inicio';
import { MisReportes } from './paginas/solicitante/mis-reportes/mis-reportes';
import { Bandeja } from './paginas/agente/bandeja/bandeja';
import { Tablero } from './paginas/agente/tablero/tablero';
import { NoEncontrada } from './paginas/no-encontrada/no-encontrada';

/**
 * SCRUM-39: rutas de la aplicación.
 * - /solicitante/... : vista del solicitante
 * - /agente/...      : vista del agente
 * Las guardas por rol (canActivate) se agregan en SCRUM-40 con el login de Keycloak.
 */
export const routes: Routes = [
  { path: '', component: Inicio, title: 'Mesa de ayuda' },
  {
    path: 'solicitante',
    children: [
      { path: '', redirectTo: 'mis-reportes', pathMatch: 'full' },
      { path: 'mis-reportes', component: MisReportes, title: 'Mis reportes' },
    ],
  },
  {
    path: 'agente',
    children: [
      { path: '', redirectTo: 'bandeja', pathMatch: 'full' },
      { path: 'bandeja', component: Bandeja, title: 'Bandeja de reportes' },
      { path: 'tablero', component: Tablero, title: 'Tablero de vencimientos' },
    ],
  },
  { path: '**', component: NoEncontrada, title: 'Página no encontrada' },
];
