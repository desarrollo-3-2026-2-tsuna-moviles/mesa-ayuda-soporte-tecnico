package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.config.UsuarioActual;
import co.edu.univalle.tiquetes.dto.ReabrirTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.service.ReaperturaService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SCRUM-50 (RF-10): el solicitante reabre su reporte cerrado. */
@RestController
@RequestMapping("/api/tiquetes/{numero}")
public class ReaperturaController {

    private final ReaperturaService servicio;

    public ReaperturaController(ReaperturaService servicio) {
        this.servicio = servicio;
    }

    // PUT /api/tiquetes/{numero}/reapertura   body: {"motivo":"El problema volvió"}
    @PutMapping("/reapertura")
    public TiqueteResponse reabrir(@PathVariable Long numero,
            @Valid @RequestBody ReabrirTiqueteRequest datos,
            Authentication usuario) {
        return servicio.reabrir(numero, datos.motivo(),
                UsuarioActual.soloReportesDe(usuario),
                UsuarioActual.nombre(usuario),
                LocalDateTime.now());
    }
}
