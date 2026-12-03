import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** SCRUM-39: se muestra cuando la ruta no existe. */
@Component({
  selector: 'app-no-encontrada',
  imports: [RouterLink],
  templateUrl: './no-encontrada.html',
})
export class NoEncontrada {}
