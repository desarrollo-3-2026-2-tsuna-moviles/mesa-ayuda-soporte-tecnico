package co.edu.univalle.tiquetes.domain;

/** RQ-01: si plazos-service está caído el reporte queda PENDIENTE y se reintenta después. */
public enum EstadoPlazo {
    PENDIENTE,
    CALCULADO
}
