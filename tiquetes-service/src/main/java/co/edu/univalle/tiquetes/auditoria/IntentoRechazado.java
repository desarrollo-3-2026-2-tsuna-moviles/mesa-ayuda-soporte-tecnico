package co.edu.univalle.tiquetes.auditoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * SCRUM-35 (RQ-03): una petición rechazada con 401 o 403.
 * Solo guarda cuándo, quién y a qué endpoint; nunca datos del recurso.
 */
@Entity
@Table(name = "intentos_rechazados")
public class IntentoRechazado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    /** Usuario del token; vacío si la petición no traía un token válido (401). */
    @Column(updatable = false, length = 120)
    private String usuario;

    @Column(nullable = false, updatable = false, length = 10)
    private String metodo;

    @Column(nullable = false, updatable = false, length = 300)
    private String endpoint;

    /** 401 o 403. */
    @Column(nullable = false, updatable = false)
    private int codigo;

    protected IntentoRechazado() {
    }

    public IntentoRechazado(LocalDateTime fecha, String usuario, String metodo, String endpoint, int codigo) {
        this.fecha = fecha;
        this.usuario = usuario;
        this.metodo = metodo;
        this.endpoint = endpoint;
        this.codigo = codigo;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public int getCodigo() {
        return codigo;
    }
}
