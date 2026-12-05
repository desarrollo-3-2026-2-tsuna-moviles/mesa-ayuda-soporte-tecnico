package co.edu.univalle.tiquetes.repository;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * RF-04 (SCRUM-26): especificaciones JPA para filtrar la bandeja de reportes
 * por estado, categoría, prioridad y responsable.
 * SCRUM-34: también por solicitante, para que cada solicitante vea solo lo suyo.
 */
public final class TiqueteSpecifications {

    private TiqueteSpecifications() {
    }

    public static Specification<Tiquete> conFiltros(
            EstadoTiquete estado,
            Categoria categoria,
            Prioridad prioridad,
            String responsable,
            String solicitante) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (categoria != null) {
                predicates.add(cb.equal(root.get("categoria"), categoria));
            }
            if (prioridad != null) {
                predicates.add(cb.equal(root.get("prioridad"), prioridad));
            }
            if (responsable != null && !responsable.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("responsable")), responsable.trim().toLowerCase()));
            }
            // SCRUM-34: el solicitante solo ve sus propios reportes
            if (solicitante != null) {
                predicates.add(cb.equal(root.get("solicitante"), solicitante));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
