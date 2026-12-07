package co.edu.univalle.plazos.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** SCRUM-49 (RF-09): nueva duración en horas para un compromiso existente. */
public record ActualizarCompromisoRequest(
        @Min(value = 1, message = "Las horas de respuesta deben ser al menos 1")
        @Max(value = 720, message = "Las horas de respuesta no pueden pasar de 720")
        int horasRespuesta) {
}
