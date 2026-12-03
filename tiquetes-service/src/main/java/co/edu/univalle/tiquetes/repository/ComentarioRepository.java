package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.Comentario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTiqueteIdOrderByFechaCreacionAscIdAsc(Long tiqueteId);
}
