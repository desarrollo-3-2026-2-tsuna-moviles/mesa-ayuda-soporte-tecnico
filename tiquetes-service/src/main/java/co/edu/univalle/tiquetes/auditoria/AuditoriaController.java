package co.edu.univalle.tiquetes.auditoria;

import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SCRUM-35 (RQ-03): el agente consulta los últimos intentos rechazados. */
@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final IntentoRechazadoRepository repositorio;

    public AuditoriaController(IntentoRechazadoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // GET /api/auditoria/rechazos   (solo agente)
    @GetMapping("/rechazos")
    public List<IntentoRechazadoResponse> rechazos() {
        List<IntentoRechazadoResponse> respuesta = new ArrayList<>();
        for (IntentoRechazado intento : repositorio.findTop100ByOrderByIdDesc()) {
            respuesta.add(IntentoRechazadoResponse.desde(intento));
        }
        return respuesta;
    }
}
