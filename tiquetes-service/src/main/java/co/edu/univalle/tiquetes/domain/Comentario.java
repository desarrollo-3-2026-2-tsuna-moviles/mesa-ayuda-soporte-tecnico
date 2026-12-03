package co.edu.univalle.tiquetes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Comentario inmutable asociado a un reporte (RF-08).
 * No expone setters ni operaciones de modificación.
 */
@Entity
@Table(name = "comentarios")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tiquete_id", nullable = false, updatable = false)
    private Tiquete tiquete;

    @Column(nullable = false, updatable = false, length = 120)
    private String autor;

    @Column(nullable = false, updatable = false, length = 2000)
    private String contenido;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    protected Comentario() {
    }

    public Comentario(Tiquete tiquete, String autor, String contenido, LocalDateTime fechaCreacion) {
        this.tiquete = Objects.requireNonNull(tiquete, "El reporte es obligatorio");
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "La fecha de creación es obligatoria");
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("El autor es obligatorio");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido es obligatorio");
        }
        this.autor = autor.trim();
        this.contenido = contenido.trim();
    }

    public Long getId() {
        return id;
    }

    public Tiquete getTiquete() {
        return tiquete;
    }

    public String getAutor() {
        return autor;
    }

    public String getContenido() {
        return contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
