import { Injectable, computed, inject, signal } from '@angular/core';
import { FiltrosBandeja, Reporte, ReportesService } from '../api/reportes.service';
import { PlazosService, TableroVencimientos } from '../api/plazos.service';

/**
 * SCRUM-41: estado compartido de reportes y tablero usando Angular Signals
 * (signal y computed, sin NgRx).
 */
@Injectable({ providedIn: 'root' })
export class TiquetesStore {
  private readonly reportesApi = inject(ReportesService);
  private readonly plazosApi = inject(PlazosService);

  readonly reportes = signal<Reporte[]>([]);
  readonly paginaActual = signal(0);
  readonly tamanoPagina = signal(20);
  readonly totalPaginas = signal(0);
  readonly totalElementos = signal(0);
  readonly filtros = signal<FiltrosBandeja>({});
  readonly cargando = signal(false);
  readonly error = signal<string | null>(null);

  readonly tablero = signal<TableroVencimientos | null>(null);
  readonly cargandoTablero = signal(false);
  readonly errorTablero = signal<string | null>(null);

  readonly hayFiltrosActivos = computed(() => {
    const f = this.filtros();
    return Boolean(
      f.estado?.trim() ||
        f.categoria?.trim() ||
        f.prioridad?.trim() ||
        f.responsable?.trim(),
    );
  });

  readonly tieneReportes = computed(() => this.reportes().length > 0);

  readonly pendientesDePlazo = computed(
    () => this.reportes().filter((r) => r.estadoPlazo === 'PENDIENTE').length,
  );

  readonly totalAlertasTablero = computed(() => {
    const t = this.tablero();
    if (!t) return 0;
    return t.vencidos.length + t.venceHoy.length + t.venceEstaSemana.length;
  });

  readonly totalVencidos = computed(() => this.tablero()?.vencidos.length ?? 0);

  cargarReportes(nuevosFiltros?: FiltrosBandeja): void {
    const consulta: FiltrosBandeja = {
      ...(nuevosFiltros !== undefined ? nuevosFiltros : this.filtros()),
    };
    const pagina = consulta.page ?? 0;
    const tamano = consulta.size ?? this.tamanoPagina();
    this.filtros.set({
      estado: consulta.estado || undefined,
      categoria: consulta.categoria || undefined,
      prioridad: consulta.prioridad || undefined,
      responsable: consulta.responsable?.trim() || undefined,
    });
    this.cargando.set(true);
    this.error.set(null);

    this.reportesApi.listar({ ...this.filtros(), page: pagina, size: tamano }).subscribe({
      next: (res) => {
        this.reportes.set(res.content);
        this.paginaActual.set(res.number);
        this.tamanoPagina.set(res.size);
        this.totalPaginas.set(res.totalPages);
        this.totalElementos.set(res.totalElements);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los reportes.');
        this.cargando.set(false);
      },
    });
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 0 || (this.totalPaginas() > 0 && pagina >= this.totalPaginas())) {
      return;
    }
    this.cargarReportes({ ...this.filtros(), page: pagina, size: this.tamanoPagina() });
  }

  limpiarFiltros(): void {
    this.cargarReportes({ page: 0, size: this.tamanoPagina() });
  }

  actualizarReporteEnLista(actualizado: Reporte): void {
    this.reportes.update((lista) =>
      lista.map((r) => (r.numero === actualizado.numero ? actualizado : r)),
    );
  }

  cargarTablero(): void {
    this.cargandoTablero.set(true);
    this.errorTablero.set(null);

    this.plazosApi.obtenerTablero().subscribe({
      next: (datos) => {
        this.tablero.set(datos);
        this.cargandoTablero.set(false);
      },
      error: () => {
        this.errorTablero.set('No se pudo cargar el tablero de vencimientos.');
        this.cargandoTablero.set(false);
      },
    });
  }
}
