import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import {
  Captura,
  Comentario,
  MovimientoHistorial,
  Reporte,
  ReportesService,
} from '../../core/api/reportes.service';

/**
 * SCRUM-44: expediente de un reporte.
 * Muestra los datos, el historial de movimientos (solo agente),
 * las capturas descargables y los comentarios.
 */
@Component({
  selector: 'app-detalle-reporte',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './detalle-reporte.html',
  styleUrl: './detalle-reporte.css',
})
export class DetalleReporte implements OnInit {
  private readonly ruta = inject(ActivatedRoute);
  private readonly api = inject(ReportesService);
  protected readonly auth = inject(AuthService);

  protected numero = 0;
  protected readonly reporte = signal<Reporte | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly historial = signal<MovimientoHistorial[]>([]);
  protected readonly capturas = signal<Captura[]>([]);
  protected readonly comentarios = signal<Comentario[]>([]);
  protected readonly comentariosDisponibles = signal(true);
  protected nuevoComentario = '';

  ngOnInit(): void {
    this.numero = Number(this.ruta.snapshot.paramMap.get('numero'));
    this.cargar();
  }

  /** Enlace para volver a la lista según el rol. */
  protected volverA(): string {
    return this.auth.tieneRol('agente') ? '/agente/bandeja' : '/solicitante/mis-reportes';
  }

  private cargar(): void {
    this.api.obtener(this.numero).subscribe({
      next: (reporte) => {
        this.reporte.set(reporte);
        this.cargarSecciones();
      },
      error: (respuesta) => this.error.set(this.mensajeDeError(respuesta.status)),
    });
  }

  private cargarSecciones(): void {
    // El historial solo lo puede ver el agente (SCRUM-34)
    if (this.auth.tieneRol('agente')) {
      this.api.historial(this.numero).subscribe({
        next: (movimientos) => this.historial.set(movimientos),
        error: () => this.historial.set([]),
      });
    }

    this.api.capturas(this.numero).subscribe({
      next: (capturas) => this.capturas.set(capturas),
      error: () => this.capturas.set([]),
    });

    this.api.comentarios(this.numero).subscribe({
      next: (comentarios) => this.comentarios.set(comentarios),
      // Si el servicio de comentarios (RF-08) todavía no está, se avisa en la vista
      error: () => this.comentariosDisponibles.set(false),
    });
  }

  protected descargar(captura: Captura): void {
    this.api.descargarCaptura(captura).subscribe((archivo) => {
      const url = URL.createObjectURL(archivo);
      const enlace = document.createElement('a');
      enlace.href = url;
      enlace.download = captura.nombreArchivo;
      enlace.click();
      URL.revokeObjectURL(url);
    });
  }

  protected comentar(): void {
    const texto = this.nuevoComentario.trim();
    const autor = this.auth.usuario();
    if (!texto || !autor) {
      return;
    }
    this.api.comentar(this.numero, autor, texto).subscribe({
      next: (comentario) => {
        this.comentarios.set([...this.comentarios(), comentario]);
        this.nuevoComentario = '';
      },
      error: () => this.error.set('No se pudo guardar el comentario'),
    });
  }

  protected tamanoLegible(bytes: number): string {
    if (bytes < 1024) {
      return bytes + ' B';
    }
    if (bytes < 1024 * 1024) {
      return Math.round(bytes / 1024) + ' KB';
    }
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  }

  private mensajeDeError(estado: number): string {
    if (estado === 403) {
      return 'No tienes permiso para ver este reporte.';
    }
    if (estado === 404) {
      return 'El reporte no existe.';
    }
    return 'No se pudo cargar el reporte. Intenta de nuevo.';
  }
}
