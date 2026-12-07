import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CONFIG } from '../config';

export type Categoria = 'HARDWARE' | 'SOFTWARE' | 'RED' | 'ACCESOS' | 'OTRO';
export type Prioridad = 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';
export type EstadoReporte = 'ABIERTO' | 'ASIGNADO' | 'EN_PROGRESO' | 'RESUELTO' | 'CERRADO';

export const CATEGORIAS: Categoria[] = ['HARDWARE', 'SOFTWARE', 'RED', 'ACCESOS', 'OTRO'];
export const PRIORIDADES: Prioridad[] = ['BAJA', 'MEDIA', 'ALTA', 'CRITICA'];
export const ESTADOS: EstadoReporte[] = ['ABIERTO', 'ASIGNADO', 'EN_PROGRESO', 'RESUELTO', 'CERRADO'];

export interface CrearReportePayload {
  titulo: string;
  descripcion: string;
  categoria: Categoria;
  prioridad: Prioridad;
}

export interface FiltrosBandeja {
  estado?: string;
  categoria?: string;
  prioridad?: string;
  responsable?: string;
  page?: number;
  size?: number;
}

export interface PaginaReportes {
  content: Reporte[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface ResumenCategoria {
  categoria: string;
  abierto: number;
  asignado: number;
  enProgreso: number;
  resuelto: number;
  cerrado: number;
  vencidos: number;
  total: number;
}

/** Datos de un reporte tal como los devuelve tiquetes-service. */
export interface Reporte {
  numero: number;
  titulo: string;
  descripcion: string;
  categoria: string;
  prioridad: string;
  estado: string;
  fechaCreacion: string;
  vencimiento: string | null;
  estadoPlazo: string | null;
  responsable: string | null;
  solicitante: string | null;
}

/** RF-05: una entrada del historial de asignaciones. */
export interface MovimientoHistorial {
  realizadoPor: string;
  responsableAnterior: string | null;
  responsableNuevo: string;
  estadoAnterior: string;
  fecha: string;
  /** SCRUM-50: solo viene en las reaperturas. */
  motivo: string | null;
}

/** RF-02: una captura adjunta. */
export interface Captura {
  id: number;
  nombreArchivo: string;
  tipoContenido: string;
  tamano: number;
  fecha: string;
  urlDescarga: string;
}

/** RF-08: un comentario del reporte. */
export interface Comentario {
  id: number;
  autor: string;
  contenido: string;
  fechaCreacion: string;
}

/** SCRUM-44: llamadas a tiquetes-service para el detalle de un reporte. */
@Injectable({ providedIn: 'root' })
export class ReportesService {
  private readonly http = inject(HttpClient);
  private readonly api = CONFIG.apis[0] + '/api/tiquetes';

  obtener(numero: number): Observable<Reporte> {
    return this.http.get<Reporte>(`${this.api}/${numero}`);
  }

  /** RF-04: bandeja paginada con filtros y ordenada por vencimiento. */
  listar(filtros: FiltrosBandeja = {}): Observable<PaginaReportes> {
    let params = new HttpParams();
    if (filtros.estado) params = params.set('estado', filtros.estado);
    if (filtros.categoria) params = params.set('categoria', filtros.categoria);
    if (filtros.prioridad) params = params.set('prioridad', filtros.prioridad);
    if (filtros.responsable) params = params.set('responsable', filtros.responsable);
    if (filtros.page !== undefined) params = params.set('page', String(filtros.page));
    if (filtros.size !== undefined) params = params.set('size', String(filtros.size));
    return this.http.get<PaginaReportes>(this.api, { params });
  }

  /** RF-01: registrar un reporte. */
  crear(datos: CrearReportePayload): Observable<Reporte> {
    return this.http.post<Reporte>(this.api, datos);
  }

  /** RF-02: adjuntar una captura en MinIO. */
  subirCaptura(numero: number, archivo: File): Observable<Captura> {
    const form = new FormData();
    form.append('archivo', archivo);
    return this.http.post<Captura>(`${this.api}/${numero}/capturas`, form);
  }

  /** RF-05: asignar o reasignar un reporte a un agente. */
  asignar(numero: number, agente: string, realizadoPor: string): Observable<Reporte> {
    return this.http.put<Reporte>(`${this.api}/${numero}/asignacion`, { agente, realizadoPor });
  }

  /** RF-06: cambiar el estado de un reporte. */
  cambiarEstado(numero: number, estado: string): Observable<Reporte> {
    return this.http.put<Reporte>(`${this.api}/${numero}/estado`, { estado });
  }

  /** RF-10: reabrir un reporte cerrado con motivo. */
  reabrir(numero: number, motivo: string): Observable<Reporte> {
    return this.http.put<Reporte>(`${this.api}/${numero}/reapertura`, { motivo });
  }

  /** RF-11 (opcional): resumen por categoría, estado y vencidos. */
  resumen(): Observable<ResumenCategoria[]> {
    return this.http.get<ResumenCategoria[]>(`${this.api}/resumen`);
  }

  historial(numero: number): Observable<MovimientoHistorial[]> {
    return this.http.get<MovimientoHistorial[]>(`${this.api}/${numero}/historial`);
  }

  capturas(numero: number): Observable<Captura[]> {
    return this.http.get<Captura[]>(`${this.api}/${numero}/capturas`);
  }

  /** La descarga se pide con HttpClient para que el interceptor agregue el token. */
  descargarCaptura(captura: Captura): Observable<Blob> {
    return this.http.get(CONFIG.apis[0] + captura.urlDescarga, { responseType: 'blob' });
  }

  comentarios(numero: number): Observable<Comentario[]> {
    return this.http.get<Comentario[]>(`${this.api}/${numero}/comentarios`);
  }

  comentar(numero: number, autor: string, contenido: string): Observable<Comentario> {
    return this.http.post<Comentario>(`${this.api}/${numero}/comentarios`, { autor, contenido });
  }
}
