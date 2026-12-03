package co.edu.univalle.plazos.dto;

import java.time.LocalDateTime;

/**
 * Un reporte dentro del tablero.
 * minutosRestantes es negativo cuando el reporte ya está vencido.
 */
public record EntradaTableroResponse(
        Long numeroTiquete,
        LocalDateTime vencimiento,
        long minutosRestantes,
        String tiempoRestante) {
}
