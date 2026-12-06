package co.edu.univalle.tiquetes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Un reporte de soporte técnico. El id es el número único del reporte. */
@Entity
@Table(name = "tiquetes")
public class Tiquete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridad prioridad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTiquete estado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    /** Se llena cuando se calcule el plazo (RF-03). Puede quedar vacío. */
    private LocalDateTime vencimiento;

    /** RQ-01: PENDIENTE si plazos-service no respondió al crear; CALCULADO cuando ya hay vencimiento. */
    @Enumerated(EnumType.STRING)
    private EstadoPlazo estadoPlazo;

    /** SCRUM-34: usuario de Keycloak que registró el reporte. */
    @Column(length = 120)
    private String solicitante;

    /** RF-05: agente que tiene el reporte. Vacío mientras nadie lo toma. */
    @Column(length = 120)
    private String responsable;

    /** SCRUM-50: cuándo se cerró; sirve para el plazo de 3 días para reabrir. */
    private LocalDateTime fechaCierre;

    public Tiquete() {
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public EstadoTiquete getEstado() {
        return estado;
    }

    public void setEstado(EstadoTiquete estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getVencimiento() {
        return vencimiento;
    }

    public void setVencimiento(LocalDateTime vencimiento) {
        this.vencimiento = vencimiento;
    }

    public EstadoPlazo getEstadoPlazo() {
        return estadoPlazo;
    }

    public void setEstadoPlazo(EstadoPlazo estadoPlazo) {
        this.estadoPlazo = estadoPlazo;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }
}
