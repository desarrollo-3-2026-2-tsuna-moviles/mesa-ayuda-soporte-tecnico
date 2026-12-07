import { Routes } from '@angular/router';
import { Inicio } from './paginas/inicio/inicio';
import { MisReportes } from './paginas/solicitante/mis-reportes/mis-reportes';
import { Bandeja } from './paginas/agente/bandeja/bandeja';
import { Tablero } from './paginas/agente/tablero/tablero';
import { Compromisos } from './paginas/agente/compromisos/compromisos';
import { Resumen } from './paginas/agente/resumen/resumen';
import { NoEncontrada } from './paginas/no-encontrada/no-encontrada';
import { SinPermiso } from './paginas/sin-permiso/sin-permiso';
import { DetalleReporte } from './paginas/detalle-reporte/detalle-reporte';
import { rolGuard } from './core/auth/auth.guard';

/**
 * SCRUM-39: rutas de la aplicación.
 * - /solicitante/... : vista del solicitante
 * - /agente/...      : vista del agente
 * SCRUM-40: cada vista está protegida con rolGuard según el rol de Keycloak.
 */
export const routes: Routes = [
  { path: '', component: Inicio, title: 'Mesa de ayuda' },
  {
    path: 'solicitante',
    canActivate: [rolGuard],
    data: { rol: 'solicitante' },
    children: [
      { path: '', redirectTo: 'mis-reportes', pathMatch: 'full' },
      { path: 'mis-reportes', component: MisReportes, title: 'Mis reportes' },
      // SCRUM-44: detalle de un reporte propio
      { path: 'reportes/:numero', component: DetalleReporte, title: 'Detalle del reporte' },
    ],
  },
  {
    path: 'agente',
    canActivate: [rolGuard],
    data: { rol: 'agente' },
    children: [
      { path: '', redirectTo: 'bandeja', pathMatch: 'full' },
      { path: 'bandeja', component: Bandeja, title: 'Bandeja de reportes' },
      { path: 'tablero', component: Tablero, title: 'Tablero de vencimientos' },
      { path: 'compromisos', component: Compromisos, title: 'Tabla de compromisos' },
      { path: 'resumen', component: Resumen, title: 'Resumen por categoría' },
      // SCRUM-44: expediente de cualquier reporte
      { path: 'reportes/:numero', component: DetalleReporte, title: 'Detalle del reporte' },
    ],
  },
  { path: 'sin-permiso', component: SinPermiso, title: 'Sin permiso' },
  { path: '**', component: NoEncontrada, title: 'Página no encontrada' },
];
