import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  CATEGORIAS,
  ESTADOS,
  PRIORIDADES,
  Reporte,
  ReportesService,
} from '../../../core/api/reportes.service';
import { AuthService } from '../../../core/auth/auth.service';
import { TiquetesStore } from '../../../core/state/tiquetes.store';

const TRANSICIONES_VALIDAS: Record<string, string[]> = {
  ASIGNADO: ['EN_PROGRESO'],
  EN_PROGRESO: ['RESUELTO'],
  RESUELTO: ['CERRADO'],
};

/**
 * SCRUM-43: vista del agente con bandeja paginada (RF-04),
 * filtros combinados, asignación/reasignación (RF-05) y cambio de estado (RF-06).
 */
@Component({
  selector: 'app-bandeja',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './bandeja.html',
  styleUrl: './bandeja.css',
})
export class Bandeja implements OnInit {
  private readonly api = inject(ReportesService);
  protected readonly auth = inject(AuthService);
  protected readonly store = inject(TiquetesStore);

  protected readonly categorias = CATEGORIAS;
  protected readonly prioridades = PRIORIDADES;
  protected readonly estados = ESTADOS;
  protected readonly agentesSugeridos = ['agente1', 'agente2'];

  protected filtroEstado = '';
  protected filtroCategoria = '';
  protected filtroPrioridad = '';
  protected filtroResponsable = '';

  protected readonly agenteSeleccionado: Record<number, string> = {};
  protected readonly mensajeAccion = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.store.cargarReportes({ page: 0, size: 20 });
  }

  protected aplicarFiltros(): void {
    this.store.cargarReportes({
      estado: this.filtroEstado || undefined,
      categoria: this.filtroCategoria || undefined,
      prioridad: this.filtroPrioridad || undefined,
      responsable: this.filtroResponsable.trim() || undefined,
      page: 0,
      size: 20,
    });
  }

  protected limpiarFiltros(): void {
    this.filtroEstado = '';
    this.filtroCategoria = '';
    this.filtroPrioridad = '';
    this.filtroResponsable = '';
    this.store.limpiarFiltros();
  }

  protected siguientesEstados(estadoActual: string): string[] {
    return TRANSICIONES_VALIDAS[estadoActual] ?? [];
  }

  protected agentePara(reporte: Reporte): string {
    return (
      this.agenteSeleccionado[reporte.numero] ??
      reporte.responsable ??
      this.auth.usuario() ??
      'agente1'
    );
  }

  protected asignar(reporte: Reporte): void {
    const agente = this.agentePara(reporte).trim();
    if (!agente) {
      return;
    }
    const realizadoPor = this.auth.usuario() ?? 'agente1';
    this.mensajeAccion.set(null);
    this.errorAccion.set(null);

    this.api.asignar(reporte.numero, agente, realizadoPor).subscribe({
      next: (actualizado) => {
        this.store.actualizarReporteEnLista(actualizado);
        this.mensajeAccion.set(`Reporte #${reporte.numero} asignado a ${agente}.`);
      },
      error: (err) => {
        this.errorAccion.set(err?.error?.mensaje ?? 'No se pudo asignar el reporte.');
      },
    });
  }

  protected cambiarEstado(reporte: Reporte, nuevoEstado: string): void {
    if (!nuevoEstado) {
      return;
    }
    this.mensajeAccion.set(null);
    this.errorAccion.set(null);

    this.api.cambiarEstado(reporte.numero, nuevoEstado).subscribe({
      next: (actualizado) => {
        this.store.actualizarReporteEnLista(actualizado);
        this.mensajeAccion.set(`Reporte #${reporte.numero} pasó a ${actualizado.estado}.`);
      },
      error: (err) => {
        this.errorAccion.set(err?.error?.mensaje ?? 'No se pudo cambiar el estado.');
      },
    });
  }
}
