package co.edu.univalle.plazos.repository;

import co.edu.univalle.plazos.domain.EntradaTablero;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntradaTableroRepository extends JpaRepository<EntradaTablero, Long> {

    Optional<EntradaTablero> findByNumeroTiquete(Long numeroTiquete);
}
