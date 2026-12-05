package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.Captura;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CapturaRepository extends JpaRepository<Captura, Long> {

    List<Captura> findByTiqueteIdOrderByIdAsc(Long tiqueteId);

    long countByTiqueteId(Long tiqueteId);

    Optional<Captura> findByIdAndTiqueteId(Long id, Long tiqueteId);
}
