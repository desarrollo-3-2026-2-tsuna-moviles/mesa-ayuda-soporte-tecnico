import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { TiquetesStore } from '../../../core/state/tiquetes.store';

/**
 * SCRUM-45: vista del agente con el tablero de vencimientos (RF-07).
 * Muestra las tres listas devueltas por plazos-service: vencidos, vence hoy y vence esta semana.
 */
@Component({
  selector: 'app-tablero',
  imports: [DatePipe, RouterLink],
  templateUrl: './tablero.html',
  styleUrl: './tablero.css',
})
export class Tablero implements OnInit {
  protected readonly store = inject(TiquetesStore);

  ngOnInit(): void {
    this.store.cargarTablero();
  }
}
