package co.edu.univalle.plazos.service;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.exception.RecursoNoEncontradoException;
import co.edu.univalle.plazos.repository.CompromisoRepository;
import org.springframework.stereotype.Service;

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
}
