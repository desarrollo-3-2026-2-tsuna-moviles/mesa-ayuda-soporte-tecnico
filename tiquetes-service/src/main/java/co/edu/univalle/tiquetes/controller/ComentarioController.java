package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.config.UsuarioActual;
import co.edu.univalle.tiquetes.dto.ComentarioResponse;
import co.edu.univalle.tiquetes.dto.CrearComentarioRequest;
import co.edu.univalle.tiquetes.service.ComentarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** RF-08: comentarios inmutables (solo creación y consulta; sin PUT, PATCH ni DELETE). */
@RestController
@RequestMapping("/api/tiquetes/{numero}/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse agregar(
            @PathVariable Long numero,
            @Valid @RequestBody CrearComentarioRequest datos,
            Authentication usuario) {
        return comentarioService.agregar(
                numero,
                datos,
                UsuarioActual.soloReportesDe(usuario),
                UsuarioActual.nombre(usuario));
    }

    @GetMapping
    public List<ComentarioResponse> listar(@PathVariable Long numero, Authentication usuario) {
        return comentarioService.listarPorTiquete(numero, UsuarioActual.soloReportesDe(usuario));
    }
}
