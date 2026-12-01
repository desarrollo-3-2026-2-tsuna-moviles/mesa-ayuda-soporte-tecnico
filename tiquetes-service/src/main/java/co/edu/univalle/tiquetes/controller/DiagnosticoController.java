package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.client.CompromisoDto;
import co.edu.univalle.tiquetes.client.PlazosClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint temporal (hito de la semana 1): comprueba que tiquetes-service
 * se comunica con plazos-service. Se elimina cuando exista RF-03.
 */
@RestController
@RequestMapping("/api/diagnostico")
public class DiagnosticoController {

    private final PlazosClient plazosClient;

    public DiagnosticoController(PlazosClient plazosClient) {
        this.plazosClient = plazosClient;
    }

    // GET /api/diagnostico/plazos?categoria=RED&prioridad=ALTA
    @GetMapping("/plazos")
    public CompromisoDto probarPlazos(@RequestParam String categoria,
                                      @RequestParam String prioridad) {
        return plazosClient.obtenerCompromiso(categoria, prioridad);
    }
}
