package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.Comentario;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.ComentarioResponse;
import co.edu.univalle.tiquetes.dto.CrearComentarioRequest;
import co.edu.univalle.tiquetes.exception.AccesoDenegadoException;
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
    public ComentarioResponse agregar(
            Long numeroTiquete,
            CrearComentarioRequest datos,
            String soloDe,
            String usuarioAutenticado) {
        Tiquete tiquete = buscarTiqueteConPermiso(numeroTiquete, soloDe);
        String autor = resolverAutor(usuarioAutenticado, datos.autor());

        Comentario comentario = new Comentario(
                tiquete,
                autor,
                datos.contenido(),
                LocalDateTime.now());

        return ComentarioResponse.desde(comentarioRepository.save(comentario));
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarPorTiquete(Long numeroTiquete, String soloDe) {
        buscarTiqueteConPermiso(numeroTiquete, soloDe);
        return comentarioRepository.findByTiqueteIdOrderByFechaCreacionAscIdAsc(numeroTiquete)
                .stream()
                .map(ComentarioResponse::desde)
                .toList();
    }

    private Tiquete buscarTiqueteConPermiso(Long numeroTiquete, String soloDe) {
        Tiquete tiquete = tiqueteRepository.findById(numeroTiquete)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numeroTiquete));
        if (soloDe != null && !soloDe.equals(tiquete.getSolicitante())) {
            throw new AccesoDenegadoException("No tienes permiso sobre este reporte");
        }
        return tiquete;
    }

    private String resolverAutor(String usuarioAutenticado, String autorRequest) {
        if (usuarioAutenticado != null && !usuarioAutenticado.isBlank()) {
            return usuarioAutenticado;
        }
        if (autorRequest != null && !autorRequest.isBlank()) {
            return autorRequest;
        }
        throw new IllegalArgumentException("El autor es obligatorio");
    }
}
