package co.edu.univalle.plazos.controller;

import co.edu.univalle.plazos.dto.RegistrarEntradaRequest;
import co.edu.univalle.plazos.dto.TableroResponse;
import co.edu.univalle.plazos.service.TableroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** RF-07: tablero de vencimientos. */
@RestController
@RequestMapping("/api/tablero")
public class TableroController {

    private final TableroService servicio;

    public TableroController(TableroService servicio) {
        this.servicio = servicio;
    }

    // GET /api/tablero
    @GetMapping
    public TableroResponse tablero() {
        return servicio.armarTablero();
    }

    // PUT /api/tablero/5   {"vencimiento":"2026-12-05T10:00:00","estadoTiquete":"ABIERTO"}
    @PutMapping("/{numero}")
    public ResponseEntity<Void> registrar(@PathVariable Long numero, @RequestBody RegistrarEntradaRequest datos) {
        try {
            servicio.registrar(numero, datos);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
}
