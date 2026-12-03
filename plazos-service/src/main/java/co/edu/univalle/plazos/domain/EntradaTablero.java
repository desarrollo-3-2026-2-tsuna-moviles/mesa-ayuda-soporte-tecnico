package co.edu.univalle.plazos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Copia que plazos-service guarda de cada reporte para armar el tablero (RF-07).
 * No lee la base de datos de tiquetes-service: la información le llega por
 * PUT /api/tablero/{numero} y, desde RF-06, por el evento TiqueteCambioDeEstado.
 */
@Entity
@Table(name = "entradas_tablero")
public class EntradaTablero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long numeroTiquete;

    @Column(nullable = false)
    private LocalDateTime vencimiento;

    /** Estado del reporte en tiquetes-service (ABIERTO, ASIGNADO, ..., RESUELTO, CERRADO). */
    @Column(nullable = false)
    private String estadoTiquete;

    public EntradaTablero() {
    }

    public Long getId() {
        return id;
    }

    public Long getNumeroTiquete() {
        return numeroTiquete;
    }

    public void setNumeroTiquete(Long numeroTiquete) {
        this.numeroTiquete = numeroTiquete;
    }

    public LocalDateTime getVencimiento() {
        return vencimiento;
    }

    public void setVencimiento(LocalDateTime vencimiento) {
        this.vencimiento = vencimiento;
    }

    public String getEstadoTiquete() {
        return estadoTiquete;
    }

    public void setEstadoTiquete(String estadoTiquete) {
        this.estadoTiquete = estadoTiquete;
    }
}
