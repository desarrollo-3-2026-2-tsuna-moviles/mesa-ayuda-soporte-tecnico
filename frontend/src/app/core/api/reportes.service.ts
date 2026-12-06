import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CONFIG } from '../config';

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
