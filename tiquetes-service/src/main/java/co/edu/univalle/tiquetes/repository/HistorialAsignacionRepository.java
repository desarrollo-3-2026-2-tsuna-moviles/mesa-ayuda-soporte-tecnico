package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.HistorialAsignacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialAsignacionRepository extends JpaRepository<HistorialAsignacion, Long> {

    /** Historial de un reporte en el orden en que ocurrió. */
    List<HistorialAsignacion> findByTiqueteIdOrderByIdAsc(Long tiqueteId);
}
