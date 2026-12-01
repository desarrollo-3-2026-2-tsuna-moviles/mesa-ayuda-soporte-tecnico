package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que envía el solicitante para registrar un reporte (RF-01). */
public record CrearTiqueteRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 120, message = "El título no puede pasar de 120 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no puede pasar de 2000 caracteres")
        String descripcion,

        @NotNull(message = "La categoría es obligatoria")
        Categoria categoria,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad) {
}
