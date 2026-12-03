package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.dto.AsignarTiqueteRequest;
import co.edu.univalle.tiquetes.dto.HistorialAsignacionResponse;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.service.AsignacionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** RF-05: asignar y reasignar un reporte y consultar su historial. */
@RestController
@RequestMapping("/api/tiquetes/{numero}")
public class AsignacionController {

    private final AsignacionService asignacionService;

    public AsignacionController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    /** Toma el reporte o lo pasa a otro agente. */
    @PutMapping("/asignacion")
    public TiqueteResponse asignar(@PathVariable Long numero, @Valid @RequestBody AsignarTiqueteRequest datos) {
        return asignacionService.asignar(numero, datos);
    }

    /** Historial de asignaciones en orden. */
    @GetMapping("/historial")
    public List<HistorialAsignacionResponse> historial(@PathVariable Long numero) {
        return asignacionService.historial(numero);
    }
}
