package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.dto.ResumenCategoriaResponse;
import co.edu.univalle.tiquetes.service.ResumenService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SCRUM-51 (RF-11 opcional): resumen de reportes por categoría para el agente. */
@RestController
@RequestMapping("/api/tiquetes/resumen")
public class ResumenController {

    private final ResumenService servicio;

    public ResumenController(ResumenService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ResumenCategoriaResponse> resumen() {
        return servicio.resumenPorCategoria();
    }
}
