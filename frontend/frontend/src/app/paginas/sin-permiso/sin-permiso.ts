import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** SCRUM-40: se muestra cuando el usuario no tiene el rol que pide la ruta. */
@Component({
  selector: 'app-sin-permiso',
  imports: [RouterLink],
  templateUrl: './sin-permiso.html',
})
export class SinPermiso {}
