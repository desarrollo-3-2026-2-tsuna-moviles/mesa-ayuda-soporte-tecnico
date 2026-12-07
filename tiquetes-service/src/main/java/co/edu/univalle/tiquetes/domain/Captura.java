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

/**
 * SCRUM-36 (RF-02): captura de pantalla adjunta a un reporte.
 * La imagen está en MinIO; aquí solo se guarda la clave del objeto y sus datos.
 */
@Entity
@Table(name = "capturas")
public class Captura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tiquete_id", nullable = false, updatable = false)
    private Tiquete tiquete;

    /** Clave del objeto en el bucket de MinIO (no el archivo). */
    @Column(nullable = false, unique = true, updatable = false, length = 200)
    private String clave;

    @Column(nullable = false, updatable = false, length = 200)
    private String nombreArchivo;

    @Column(nullable = false, updatable = false, length = 50)
    private String tipoContenido;

    @Column(nullable = false, updatable = false)
    private long tamano;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    protected Captura() {
    }

    public Captura(Tiquete tiquete, String clave, String nombreArchivo, String tipoContenido,
            long tamano, LocalDateTime fecha) {
        this.tiquete = tiquete;
        this.clave = clave;
        this.nombreArchivo = nombreArchivo;
        this.tipoContenido = tipoContenido;
        this.tamano = tamano;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public Tiquete getTiquete() {
        return tiquete;
    }

    public String getClave() {
        return clave;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }

    public long getTamano() {
        return tamano;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
