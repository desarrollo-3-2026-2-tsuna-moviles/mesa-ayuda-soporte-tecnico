package co.edu.univalle.tiquetes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** RF-05: datos para tomar o reasignar un reporte. */
public record AsignarTiqueteRequest(
        @NotBlank(message = "El agente es obligatorio")
        @Size(max = 120, message = "El agente no puede pasar de 120 caracteres")
        String agente,

        @NotBlank(message = "Quién realiza la asignación es obligatorio")
        @Size(max = 120, message = "Quién realiza la asignación no puede pasar de 120 caracteres")
        String realizadoPor) {
}
