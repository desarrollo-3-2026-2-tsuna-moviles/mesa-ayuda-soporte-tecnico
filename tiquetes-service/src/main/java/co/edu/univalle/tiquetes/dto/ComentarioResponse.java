package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.Comentario;
import java.time.LocalDateTime;

/** Respuesta de consulta o creación de un comentario (RF-08). */
public record ComentarioResponse(
        Long id,
        Long tiqueteNumero,
        String autor,
        String contenido,
        LocalDateTime fechaCreacion) {

    public static ComentarioResponse desde(Comentario comentario) {
        return new ComentarioResponse(
                comentario.getId(),
                comentario.getTiquete().getId(),
                comentario.getAutor(),
                comentario.getContenido(),
                comentario.getFechaCreacion());
    }
}
