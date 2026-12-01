package co.edu.univalle.plazos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Una fila de la tabla de compromisos: cuántas horas hay para responder
 * un reporte de cierta categoría y prioridad.
 */
@Entity
@Table(name = "compromisos",
       uniqueConstraints = @UniqueConstraint(columnNames = {"categoria", "prioridad"}))
public class Compromiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridad prioridad;

    @Column(nullable = false)
    private int horasRespuesta;

    protected Compromiso() {
        // requerido por JPA
    }

    public Compromiso(Categoria categoria, Prioridad prioridad, int horasRespuesta) {
        this.categoria = categoria;
        this.prioridad = prioridad;
        this.horasRespuesta = horasRespuesta;
    }

    public Long getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public int getHorasRespuesta() {
        return horasRespuesta;
    }

    public void setHorasRespuesta(int horasRespuesta) {
        this.horasRespuesta = horasRespuesta;
    }
}
