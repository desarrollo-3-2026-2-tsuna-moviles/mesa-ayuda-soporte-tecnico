package co.edu.univalle.plazos.service;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.exception.RecursoNoEncontradoException;
import co.edu.univalle.plazos.repository.CompromisoRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompromisoService {

    private final CompromisoRepository repository;

    public CompromisoService(CompromisoRepository repository) {
        this.repository = repository;
    }

    public Compromiso buscar(Categoria categoria, Prioridad prioridad) {
        return repository.findByCategoriaAndPrioridad(categoria, prioridad)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay compromiso para " + categoria + " / " + prioridad));
    }

    /** SCRUM-49 (RF-09): lista todos los compromisos ordenados por categoría y prioridad. */
    @Transactional(readOnly = true)
    public List<Compromiso> listarTodos() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Compromiso::getCategoria)
                        .thenComparing(Compromiso::getPrioridad))
                .toList();
    }

    /** SCRUM-49 (RF-09): actualiza las horas del compromiso para futuros reportes. */
    @Transactional
    public Compromiso actualizarHoras(Long id, int horasRespuesta) {
        if (horasRespuesta < 1) {
            throw new IllegalArgumentException("Las horas de respuesta deben ser al menos 1");
        }
        Compromiso compromiso = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el compromiso " + id));
        compromiso.setHorasRespuesta(horasRespuesta);
        return repository.save(compromiso);
    }
}
