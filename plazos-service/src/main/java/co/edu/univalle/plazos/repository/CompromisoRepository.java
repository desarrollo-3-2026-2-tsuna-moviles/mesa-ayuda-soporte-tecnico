package co.edu.univalle.plazos.repository;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompromisoRepository extends JpaRepository<Compromiso, Long> {

    Optional<Compromiso> findByCategoriaAndPrioridad(Categoria categoria, Prioridad prioridad);
}
