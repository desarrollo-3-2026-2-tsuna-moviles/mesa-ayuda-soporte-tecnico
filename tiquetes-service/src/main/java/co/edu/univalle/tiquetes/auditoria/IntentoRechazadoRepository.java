package co.edu.univalle.tiquetes.auditoria;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IntentoRechazadoRepository extends JpaRepository<IntentoRechazado, Long> {

    /** Los 100 rechazos más recientes. */
    List<IntentoRechazado> findTop100ByOrderByIdDesc();
}
