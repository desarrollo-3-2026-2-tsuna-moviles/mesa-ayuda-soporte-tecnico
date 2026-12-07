package co.edu.univalle.tiquetes.domain;

import java.time.LocalDateTime;

/**
 * Regla de vencimiento de un reporte.
 * Es Java puro (sin Spring) para poder probarla sin base de datos ni red (RQ-02).
 */
public class CalculadoraVencimiento {

    /**
     * Calcula la fecha límite de respuesta.
     * vencimiento = fechaCreacion + horasRespuesta
     */
    public LocalDateTime calcularVencimiento(LocalDateTime fechaCreacion, int horasRespuesta) {
        if (fechaCreacion == null) {
            throw new IllegalArgumentException("La fecha de creación es obligatoria");
        }
        if (horasRespuesta <= 0) {
            throw new IllegalArgumentException("Las horas de respuesta deben ser mayores que cero");
        }
        return fechaCreacion.plusHours(horasRespuesta + 1);
    }

    /**
     * Indica si el reporte ya está vencido.
     * La fecha actual llega como parámetro para que las pruebas no dependan del reloj.
     */
    public boolean estaVencido(LocalDateTime vencimiento, LocalDateTime ahora) {
        if (vencimiento == null || ahora == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias");
        }
        return ahora.isAfter(vencimiento);
    }
}
