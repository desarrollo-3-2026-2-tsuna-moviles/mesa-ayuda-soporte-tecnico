package co.edu.univalle.tiquetes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para agregar un comentario inmutable a un reporte (RF-08). */
public record CrearComentarioRequest(
        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 120, message = "El autor no puede pasar de 120 caracteres")
        String autor,

        @NotBlank(message = "El contenido es obligatorio")
        @Size(max = 2000, message = "El contenido no puede pasar de 2000 caracteres")
        String contenido) {
}
