package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.Tiquete;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiqueteRepository extends JpaRepository<Tiquete, Long> {
}
