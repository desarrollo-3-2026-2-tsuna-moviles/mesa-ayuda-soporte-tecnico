package co.edu.univalle.plazos.controller;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.dto.CompromisoResponse;
import co.edu.univalle.plazos.service.CompromisoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compromisos")
public class CompromisoController {

    private final CompromisoService service;

    public CompromisoController(CompromisoService service) {
        this.service = service;
    }

    // GET /api/compromisos?categoria=HARDWARE&prioridad=ALTA
    @GetMapping
    public CompromisoResponse buscar(@RequestParam Categoria categoria,
                                     @RequestParam Prioridad prioridad) {
        return CompromisoResponse.desde(service.buscar(categoria, prioridad));
    }
}
