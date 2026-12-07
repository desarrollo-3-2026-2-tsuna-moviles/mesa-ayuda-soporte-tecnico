package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.ResumenCategoriaResponse;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** SCRUM-51 (RF-11 opcional): resumen de reportes por categoría, estado y vencidos. */
@Service
public class ResumenService {

    private final TiqueteRepository repositorio;

    public ResumenService(TiqueteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<ResumenCategoriaResponse> resumenPorCategoria() {
        return resumenPorCategoria(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<ResumenCategoriaResponse> resumenPorCategoria(LocalDateTime ahora) {
        List<Tiquete> todos = repositorio.findAll();
        Map<Categoria, Contadores> conteos = new EnumMap<>(Categoria.class);
        for (Categoria c : Categoria.values()) {
            conteos.put(c, new Contadores());
        }

        for (Tiquete t : todos) {
            Contadores c = conteos.get(t.getCategoria());
            if (c == null) continue;
            switch (t.getEstado()) {
                case ABIERTO -> c.abierto++;
                case ASIGNADO -> c.asignado++;
                case EN_PROGRESO -> c.enProgreso++;
                case RESUELTO -> c.resuelto++;
                case CERRADO -> c.cerrado++;
            }
            if (estaVencido(t, ahora)) {
                c.vencidos++;
            }
        }

        return conteos.entrySet().stream()
                .map(entry -> {
                    Contadores c = entry.getValue();
                    long total = c.abierto + c.asignado + c.enProgreso + c.resuelto + c.cerrado;
                    return new ResumenCategoriaResponse(
                            entry.getKey(),
                            c.abierto,
                            c.asignado,
                            c.enProgreso,
                            c.resuelto,
                            c.cerrado,
                            c.vencidos,
                            total);
                })
                .toList();
    }

    private boolean estaVencido(Tiquete t, LocalDateTime ahora) {
        if (t.getVencimiento() == null) {
            return false;
        }
        if (t.getEstado() == EstadoTiquete.RESUELTO || t.getEstado() == EstadoTiquete.CERRADO) {
            return false;
        }
        return t.getVencimiento().isBefore(ahora);
    }

    private static class Contadores {
        long abierto;
        long asignado;
        long enProgreso;
        long resuelto;
        long cerrado;
        long vencidos;
    }
}
