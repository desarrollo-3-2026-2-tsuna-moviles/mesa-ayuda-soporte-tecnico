package co.edu.univalle.plazos.controller;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.dto.ActualizarCompromisoRequest;
import co.edu.univalle.plazos.dto.CompromisoResponse;
import co.edu.univalle.plazos.service.CompromisoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    /** SCRUM-49 (RF-09): listar todos los compromisos (solo agente). */
    @GetMapping("/todos")
    public List<CompromisoResponse> listarTodos() {
        return service.listarTodos().stream()
                .map(CompromisoResponse::desde)
                .toList();
    }

    /** SCRUM-49 (RF-09): modificar horas de un compromiso para nuevos reportes (solo agente). */
    @PutMapping("/{id}")
    public CompromisoResponse actualizar(@PathVariable Long id,
                                           @Valid @RequestBody ActualizarCompromisoRequest datos) {
        return CompromisoResponse.desde(service.actualizarHoras(id, datos.horasRespuesta()));
    }
}
