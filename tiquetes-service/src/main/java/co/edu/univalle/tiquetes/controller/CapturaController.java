package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.config.UsuarioActual;
import co.edu.univalle.tiquetes.domain.Captura;
import co.edu.univalle.tiquetes.dto.CapturaResponse;
import co.edu.univalle.tiquetes.service.CapturaService;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** SCRUM-36 (RF-02): adjuntar, listar y descargar capturas de un reporte. */
@RestController
@RequestMapping("/api/tiquetes/{numero}/capturas")
public class CapturaController {

    private final CapturaService servicio;

    public CapturaController(CapturaService servicio) {
        this.servicio = servicio;
    }

    // POST /api/tiquetes/{numero}/capturas   (multipart/form-data, campo "archivo")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CapturaResponse adjuntar(@PathVariable Long numero,
            @RequestParam("archivo") MultipartFile archivo,
            Authentication usuario) {
        return servicio.adjuntar(numero, archivo, UsuarioActual.soloReportesDe(usuario));
    }

    // GET /api/tiquetes/{numero}/capturas
    @GetMapping
    public List<CapturaResponse> listar(@PathVariable Long numero, Authentication usuario) {
        return servicio.listar(numero, UsuarioActual.soloReportesDe(usuario));
    }

    // GET /api/tiquetes/{numero}/capturas/{id}   descarga la imagen
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> descargar(@PathVariable Long numero, @PathVariable Long id,
            Authentication usuario) {
        Captura captura = servicio.buscarCaptura(numero, id, UsuarioActual.soloReportesDe(usuario));
        byte[] contenido = servicio.leerArchivo(captura);

        HttpHeaders encabezados = new HttpHeaders();
        encabezados.setContentType(MediaType.parseMediaType(captura.getTipoContenido()));
        encabezados.setContentDisposition(ContentDisposition.attachment()
                .filename(captura.getNombreArchivo())
                .build());
        return new ResponseEntity<>(contenido, encabezados, HttpStatus.OK);
    }
}
