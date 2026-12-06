package co.edu.univalle.tiquetes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** SCRUM-50 (RF-10): motivo por el que el solicitante reabre su reporte. */
public record ReabrirTiqueteRequest(
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 500, message = "El motivo no puede pasar de 500 caracteres")
        String motivo) {
}
