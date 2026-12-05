package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import jakarta.validation.constraints.NotNull;

/** SCRUM-34: nuevo estado que se le quiere dar a un reporte. */
public record CambiarEstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoTiquete estado) {
}
