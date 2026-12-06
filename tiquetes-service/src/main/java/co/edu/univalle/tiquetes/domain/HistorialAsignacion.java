package co.edu.univalle.tiquetes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * RF-05: una entrada del historial de asignaciones de un reporte.
 * Guarda quién hizo el movimiento, cuándo y desde qué estado.
 * No tiene setters: una vez guardada no se modifica.
 */
@Entity
@Table(name = "historial_asignaciones")
public class HistorialAsignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tiquete_id", nullable = false, updatable = false)
    private Tiquete tiquete;

    /** Agente que hizo el movimiento. */
    @Column(nullable = false, updatable = false, length = 120)
    private String realizadoPor;

    /** Responsable que tenía el reporte antes. Vacío si nadie lo tenía. */
    @Column(updatable = false, length = 120)
    private String responsableAnterior;

    /** Nuevo responsable del reporte. */
    @Column(nullable = false, updatable = false, length = 120)
    private String responsableNuevo;

    /** Estado en el que estaba el reporte cuando se hizo el movimiento. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private EstadoTiquete estadoAnterior;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    /** SCRUM-50: motivo cuando el movimiento es una reapertura; vacío en las asignaciones. */
    @Column(updatable = false, length = 500)
    private String motivo;

    protected HistorialAsignacion() {
    }

    public HistorialAsignacion(Tiquete tiquete, String realizadoPor, String responsableAnterior,
            String responsableNuevo, EstadoTiquete estadoAnterior, LocalDateTime fecha) {
        this.tiquete = tiquete;
        this.realizadoPor = realizadoPor;
        this.responsableAnterior = responsableAnterior;
        this.responsableNuevo = responsableNuevo;
        this.estadoAnterior = estadoAnterior;
        this.fecha = fecha;
    }

    /** SCRUM-50: movimiento con motivo (reapertura de un reporte cerrado). */
    public HistorialAsignacion(Tiquete tiquete, String realizadoPor, String responsableAnterior,
            String responsableNuevo, EstadoTiquete estadoAnterior, LocalDateTime fecha, String motivo) {
        this(tiquete, realizadoPor, responsableAnterior, responsableNuevo, estadoAnterior, fecha);
        this.motivo = motivo;
    }

    public Long getId() {
        return id;
    }

    public Tiquete getTiquete() {
        return tiquete;
    }

    public String getRealizadoPor() {
        return realizadoPor;
    }

    public String getResponsableAnterior() {
        return responsableAnterior;
    }

    public String getResponsableNuevo() {
        return responsableNuevo;
    }

    public EstadoTiquete getEstadoAnterior() {
        return estadoAnterior;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getMotivo() {
        return motivo;
    }
}
