package co.edu.univalle.plazos.dto;

import java.time.LocalDateTime;

/** Datos para registrar o actualizar un reporte en el tablero. */
public record RegistrarEntradaRequest(LocalDateTime vencimiento, String estadoTiquete) {
}
