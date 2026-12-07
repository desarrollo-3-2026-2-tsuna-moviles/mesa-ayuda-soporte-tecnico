import { Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  CATEGORIAS,
  Categoria,
  PRIORIDADES,
  Prioridad,
  Reporte,
  ReportesService,
} from '../../../core/api/reportes.service';
import { TiquetesStore } from '../../../core/state/tiquetes.store';

const MAX_CAPTURAS = 3;
const MAX_TAMANO_BYTES = 5 * 1024 * 1024;
const TIPOS_IMAGEN_PERMITIDOS = new Set(['image/png', 'image/jpeg', 'image/webp']);

/**
 * SCRUM-42: vista del solicitante.
 * Permite registrar un reporte con hasta 3 capturas (RF-01, RF-02, RQ-01)
 * y consultar/cerrar sus propios reportes paginados.
 */
@Component({
  selector: 'app-mis-reportes',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './mis-reportes.html',
  styleUrl: './mis-reportes.css',
})
export class MisReportes implements OnInit {
  private readonly api = inject(ReportesService);
  protected readonly store = inject(TiquetesStore);

  protected readonly categorias = CATEGORIAS;
  protected readonly prioridades = PRIORIDADES;

  protected titulo = '';
  protected descripcion = '';
  protected categoria: Categoria = 'HARDWARE';
  protected prioridad: Prioridad = 'MEDIA';
  protected archivosSeleccionados: File[] = [];

  protected readonly enviando = signal(false);
  protected readonly errorFormulario = signal<string | null>(null);
  protected readonly ultimoCreado = signal<Reporte | null>(null);
  protected readonly avisoCapturas = signal<string | null>(null);
  private readonly inputCapturas = viewChild<ElementRef<HTMLInputElement>>('inputCapturas');

  ngOnInit(): void {
    this.store.cargarReportes({ page: 0, size: 20 });
  }

  protected seleccionarArchivos(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const lista = Array.from(input.files ?? []);
    this.errorFormulario.set(null);

    if (lista.length > MAX_CAPTURAS) {
      this.errorFormulario.set(`Solo puedes adjuntar hasta ${MAX_CAPTURAS} capturas por reporte.`);
      this.archivosSeleccionados = [];
      input.value = '';
      return;
    }

    const muyGrande = lista.find((f) => f.size > MAX_TAMANO_BYTES);
    if (muyGrande) {
      this.errorFormulario.set(`La imagen "${muyGrande.name}" supera el límite de 5 MB.`);
      this.archivosSeleccionados = [];
      input.value = '';
      return;
    }

    const tipoInvalido = lista.find((f) => f.type && !TIPOS_IMAGEN_PERMITIDOS.has(f.type));
    if (tipoInvalido) {
      this.errorFormulario.set('Solo se permiten imágenes PNG, JPG o WEBP.');
      this.archivosSeleccionados = [];
      input.value = '';
      return;
    }

    this.archivosSeleccionados = lista;
  }

  protected registrar(): void {
    const titulo = this.titulo.trim();
    const descripcion = this.descripcion.trim();
    if (!titulo || !descripcion) {
      this.errorFormulario.set('Título y descripción son obligatorios.');
      return;
    }

    this.enviando.set(true);
    this.errorFormulario.set(null);
    this.avisoCapturas.set(null);
    this.ultimoCreado.set(null);

    this.api
      .crear({
        titulo,
        descripcion,
        categoria: this.categoria,
        prioridad: this.prioridad,
      })
      .subscribe({
        next: (creado) => {
          if (this.archivosSeleccionados.length > 0) {
            const subidas = this.archivosSeleccionados.map((archivo) =>
              this.api.subirCaptura(creado.numero, archivo),
            );
            forkJoin(subidas).subscribe({
              next: () => this.finalizarRegistro(creado),
              error: () => {
                this.avisoCapturas.set(
                  `El reporte #${creado.numero} se creó, pero falló la subida de alguna captura. Puedes reintentar desde el detalle.`,
                );
                this.finalizarRegistro(creado);
              },
            });
          } else {
            this.finalizarRegistro(creado);
          }
        },
        error: (err) => {
          this.errorFormulario.set(
            err?.error?.mensaje ?? 'No se pudo registrar el reporte. Intenta de nuevo.',
          );
          this.enviando.set(false);
        },
      });
  }

  private finalizarRegistro(creado: Reporte): void {
    this.ultimoCreado.set(creado);
    this.titulo = '';
    this.descripcion = '';
    this.archivosSeleccionados = [];
    const el = this.inputCapturas()?.nativeElement;
    if (el) {
      el.value = '';
    }
    this.enviando.set(false);
    this.store.cargarReportes({ page: 0, size: 20 });
  }

  protected actualizarLista(): void {
    this.ultimoCreado.set(null);
    this.avisoCapturas.set(null);
    this.store.cargarReportes();
  }

  protected cerrarReporte(reporte: Reporte): void {
    this.api.cambiarEstado(reporte.numero, 'CERRADO').subscribe({
      next: (actualizado) => this.store.actualizarReporteEnLista(actualizado),
      error: (err) =>
        this.store.error.set(err?.error?.mensaje ?? 'No se pudo cerrar el reporte.'),
    });
  }
}
