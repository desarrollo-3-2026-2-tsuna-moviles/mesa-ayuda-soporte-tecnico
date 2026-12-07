import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Compromiso, PlazosService } from '../../../core/api/plazos.service';

/**
 * SCRUM-49 (RF-09 opcional): administración de la tabla de compromisos por categoría y prioridad.
 * Los cambios aplican únicamente a los reportes nuevos.
 */
@Component({
  selector: 'app-compromisos',
  imports: [FormsModule],
  templateUrl: './compromisos.html',
  styleUrl: './compromisos.css',
})
export class Compromisos implements OnInit {
  private readonly plazosApi = inject(PlazosService);

  protected readonly compromisos = signal<Compromiso[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly aviso = signal<string | null>(null);
  protected readonly horasEditadas: Record<number, number> = {};

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.plazosApi.listarCompromisos().subscribe({
      next: (lista) => {
        this.compromisos.set(lista);
        for (const item of lista) {
          this.horasEditadas[item.id] = item.horasRespuesta;
        }
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar la tabla de compromisos.');
        this.cargando.set(false);
      },
    });
  }

  protected guardar(item: Compromiso): void {
    const nuevasHoras = Number(this.horasEditadas[item.id]);
    if (!Number.isInteger(nuevasHoras) || nuevasHoras < 1) {
      this.error.set('Las horas de respuesta deben ser un entero mayor o igual a 1.');
      return;
    }
    this.error.set(null);
    this.aviso.set(null);

    this.plazosApi.actualizarCompromiso(item.id, nuevasHoras).subscribe({
      next: (actualizado) => {
        this.compromisos.update((lista) =>
          lista.map((c) => (c.id === actualizado.id ? actualizado : c)),
        );
        this.horasEditadas[actualizado.id] = actualizado.horasRespuesta;
        this.aviso.set(
          `Compromiso ${actualizado.categoria} / ${actualizado.prioridad} actualizado a ${actualizado.horasRespuesta} h (aplica a nuevos reportes).`,
        );
      },
      error: (err) => {
        this.error.set(err?.error?.mensaje ?? 'No se pudo actualizar el compromiso.');
      },
    });
  }
}
