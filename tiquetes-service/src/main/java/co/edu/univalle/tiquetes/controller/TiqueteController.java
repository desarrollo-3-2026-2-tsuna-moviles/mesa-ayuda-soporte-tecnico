package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.service.TiqueteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tiquetes")
public class TiqueteController {

    private final TiqueteService servicio;

    public TiqueteController(TiqueteService servicio) {
        this.servicio = servicio;
    }

    /** RF-01: registrar un reporte. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TiqueteResponse crear(@Valid @RequestBody CrearTiqueteRequest datos) {
        return servicio.crear(datos);
    }

    @GetMapping("/{numero}")
    public TiqueteResponse buscar(@PathVariable Long numero) {
        return servicio.buscarPorNumero(numero);
    }

    /** Listado simple; la bandeja paginada con filtros es RF-04 (SCRUM-26). */
    @GetMapping
    public List<TiqueteResponse> listar() {
        return servicio.listar();
    }
}
