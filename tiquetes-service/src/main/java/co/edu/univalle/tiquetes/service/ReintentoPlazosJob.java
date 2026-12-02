package co.edu.univalle.tiquetes.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * RQ-01: cada 10 segundos intenta completar el plazo de los reportes que
 * se registraron mientras plazos-service estaba caído.
 */
@Component
public class ReintentoPlazosJob {

    private final TiqueteService tiqueteService;

    public ReintentoPlazosJob(TiqueteService tiqueteService) {
        this.tiqueteService = tiqueteService;
    }

    @Scheduled(fixedDelayString = "${plazos.reintento-ms:10000}")
    public void reintentar() {
        tiqueteService.reintentarPendientes();
    }
}
