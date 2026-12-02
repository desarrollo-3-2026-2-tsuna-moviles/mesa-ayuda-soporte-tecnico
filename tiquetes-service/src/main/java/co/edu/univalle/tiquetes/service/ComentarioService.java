package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.Comentario;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.ComentarioResponse;
import co.edu.univalle.tiquetes.dto.CrearComentarioRequest;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.ComentarioRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestión de comentarios inmutables en un reporte (RF-08). */
@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TiqueteRepository tiqueteRepository;

    public ComentarioService(ComentarioRepository comentarioRepository, TiqueteRepository tiqueteRepository) {
        this.comentarioRepository = comentarioRepository;
        this.tiqueteRepository = tiqueteRepository;
    }

    @Transactional
    public ComentarioResponse agregar(Long numeroTiquete, CrearComentarioRequest datos) {
        Tiquete tiquete = tiqueteRepository.findById(numeroTiquete)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numeroTiquete));

        Comentario comentario = new Comentario(
                tiquete,
                datos.autor(),
                datos.contenido(),
                LocalDateTime.now());

        return ComentarioResponse.desde(comentarioRepository.save(comentario));
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarPorTiquete(Long numeroTiquete) {
        if (!tiqueteRepository.existsById(numeroTiquete)) {
            throw new RecursoNoEncontradoException("No existe el reporte " + numeroTiquete);
        }
        return comentarioRepository.findByTiqueteIdOrderByFechaCreacionAscIdAsc(numeroTiquete)
                .stream()
                .map(ComentarioResponse::desde)
                .toList();
    }
}
