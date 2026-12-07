package co.edu.univalle.plazos.dto;

import java.time.LocalDateTime;
import java.util.List;

/** RF-07: las tres listas del tablero, calculadas con la hora del servidor. */
public record TableroResponse(
        LocalDateTime horaServidor,
        List<EntradaTableroResponse> vencidos,
        List<EntradaTableroResponse> venceHoy,
        List<EntradaTableroResponse> venceEstaSemana) {
}
