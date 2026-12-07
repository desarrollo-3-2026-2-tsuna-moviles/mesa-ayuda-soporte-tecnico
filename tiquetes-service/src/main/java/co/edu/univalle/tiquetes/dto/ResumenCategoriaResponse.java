package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.Categoria;

/** SCRUM-51 (RF-11 opcional): conteo de reportes por estado y vencidos para una categoría. */
public record ResumenCategoriaResponse(
        Categoria categoria,
        long abierto,
        long asignado,
        long enProgreso,
        long resuelto,
        long cerrado,
        long vencidos,
        long total) {
}
