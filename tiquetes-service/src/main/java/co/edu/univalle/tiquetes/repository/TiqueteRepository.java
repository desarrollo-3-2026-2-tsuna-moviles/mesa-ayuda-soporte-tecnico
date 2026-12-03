package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.Tiquete;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TiqueteRepository extends JpaRepository<Tiquete, Long>, JpaSpecificationExecutor<Tiquete> {

    /** Reportes que se crearon con plazos-service caído y todavía no tienen vencimiento. */
    List<Tiquete> findByEstadoPlazoOrderByIdAsc(EstadoPlazo estadoPlazo);
}
