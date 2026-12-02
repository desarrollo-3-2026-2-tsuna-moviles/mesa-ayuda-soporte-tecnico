package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.dto.ComentarioResponse;
import co.edu.univalle.tiquetes.dto.CrearComentarioRequest;
import co.edu.univalle.tiquetes.service.ComentarioService;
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
            @Valid @RequestBody CrearComentarioRequest datos) {
        return comentarioService.agregar(numero, datos);
    }

    @GetMapping
    public List<ComentarioResponse> listar(@PathVariable Long numero) {
        return comentarioService.listarPorTiquete(numero);
    }
}
