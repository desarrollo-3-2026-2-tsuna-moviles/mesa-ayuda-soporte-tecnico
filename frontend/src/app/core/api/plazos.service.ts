import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CONFIG } from '../config';

/** RF-07: una entrada dentro del tablero de vencimientos. */
export interface EntradaTablero {
  numeroTiquete: number;
  vencimiento: string;
  minutosRestantes: number;
  tiempoRestante: string;
}

/** RF-07: respuesta de GET /api/tablero en plazos-service. */
export interface TableroVencimientos {
  horaServidor: string;
  vencidos: EntradaTablero[];
  venceHoy: EntradaTablero[];
  venceEstaSemana: EntradaTablero[];
}

/** RF-09: compromiso de tiempo por categoría y prioridad. */
export interface Compromiso {
  id: number;
  categoria: string;
  prioridad: string;
  horasRespuesta: number;
}

/** Cliente HTTP hacia plazos-service (puerto 8082). */
@Injectable({ providedIn: 'root' })
export class PlazosService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = CONFIG.apis[1];

  obtenerTablero(): Observable<TableroVencimientos> {
    return this.http.get<TableroVencimientos>(`${this.baseUrl}/api/tablero`);
  }

  listarCompromisos(): Observable<Compromiso[]> {
    return this.http.get<Compromiso[]>(`${this.baseUrl}/api/compromisos/todos`);
  }

  actualizarCompromiso(id: number, horasRespuesta: number): Observable<Compromiso> {
    return this.http.put<Compromiso>(`${this.baseUrl}/api/compromisos/${id}`, { horasRespuesta });
  }
}
