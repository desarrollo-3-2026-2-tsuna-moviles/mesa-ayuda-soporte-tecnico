import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ReportesService, ResumenCategoria } from '../../../core/api/reportes.service';

/**
 * SCRUM-51 (RF-11 opcional): vista resumen por categoría, estado y vencidos.
 */
@Component({
  selector: 'app-resumen',
  imports: [],
  templateUrl: './resumen.html',
  styleUrl: './resumen.css',
})
export class Resumen implements OnInit {
  private readonly api = inject(ReportesService);

  protected readonly filas = signal<ResumenCategoria[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly totales = computed(() =>
    this.filas().reduce(
      (acc, f) => ({
        abierto: acc.abierto + f.abierto,
        asignado: acc.asignado + f.asignado,
        enProgreso: acc.enProgreso + f.enProgreso,
        resuelto: acc.resuelto + f.resuelto,
        cerrado: acc.cerrado + f.cerrado,
        vencidos: acc.vencidos + f.vencidos,
        total: acc.total + f.total,
      }),
      { abierto: 0, asignado: 0, enProgreso: 0, resuelto: 0, cerrado: 0, vencidos: 0, total: 0 },
    ),
  );

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.api.resumen().subscribe({
      next: (datos) => {
        this.filas.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el resumen por categoría.');
        this.cargando.set(false);
      },
    });
  }
}
