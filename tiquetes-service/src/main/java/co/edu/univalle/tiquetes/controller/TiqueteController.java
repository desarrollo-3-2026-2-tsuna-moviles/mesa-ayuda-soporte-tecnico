package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.config.UsuarioActual;
import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.service.TiqueteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public TiqueteResponse crear(@Valid @RequestBody CrearTiqueteRequest datos, Authentication usuario) {
        return servicio.crear(datos, UsuarioActual.nombre(usuario));
    }

    @GetMapping("/{numero}")
    public TiqueteResponse buscar(@PathVariable Long numero, Authentication usuario) {
        // SCRUM-34: el solicitante solo puede ver sus propios reportes
        return servicio.buscarPorNumero(numero, UsuarioActual.soloReportesDe(usuario));
    }

    /** RF-04 (SCRUM-26): bandeja paginada con filtros y ordenada por vencimiento. */
    @GetMapping
    public Page<TiqueteResponse> listar(
            @RequestParam(required = false) EstadoTiquete estado,
            @RequestParam(required = false) Categoria categoria,
            @RequestParam(required = false) Prioridad prioridad,
            @RequestParam(required = false) String responsable,
            @PageableDefault(size = 20, sort = "vencimiento", direction = Sort.Direction.ASC) Pageable pageable,
            Authentication usuario) {
        // SCRUM-34: el agente ve la bandeja completa; el solicitante solo lo suyo
        String soloDe = UsuarioActual.soloReportesDe(usuario);
        return servicio.listar(estado, categoria, prioridad, responsable, soloDe, pageable);
    }
}
