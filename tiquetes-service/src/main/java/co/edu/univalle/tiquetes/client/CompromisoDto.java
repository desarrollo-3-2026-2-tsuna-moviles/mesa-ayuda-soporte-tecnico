package co.edu.univalle.tiquetes.client;

/** Respuesta de plazos-service (ver docs/contrato-plazos.md). */
public record CompromisoDto(String categoria, String prioridad, int horasRespuesta) {
}
