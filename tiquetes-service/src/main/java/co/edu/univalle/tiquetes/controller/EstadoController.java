package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.config.UsuarioActual;
import co.edu.univalle.tiquetes.dto.CambiarEstadoRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.service.CambioEstadoService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SCRUM-34: cambiar el estado de un reporte (agente) o cerrarlo (solicitante). */
@RestController
@RequestMapping("/api/tiquetes/{numero}")
public class EstadoController {

    private final CambioEstadoService servicio;

    public EstadoController(CambioEstadoService servicio) {
        this.servicio = servicio;
    }

    // PUT /api/tiquetes/{numero}/estado   body: {"estado":"EN_PROGRESO"}
    @PutMapping("/estado")
    public TiqueteResponse cambiarEstado(@PathVariable Long numero,
            @Valid @RequestBody CambiarEstadoRequest datos,
            Authentication usuario) {
        return servicio.cambiarEstado(numero, datos.estado(), UsuarioActual.soloReportesDe(usuario));
    }
}
