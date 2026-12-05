package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.almacen.AlmacenCapturas;
import co.edu.univalle.tiquetes.domain.Captura;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CapturaResponse;
import co.edu.univalle.tiquetes.exception.AccesoDenegadoException;
import co.edu.univalle.tiquetes.exception.CapturaInvalidaException;
import co.edu.univalle.tiquetes.exception.LimiteDeCapturasException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.CapturaRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * SCRUM-36 (RF-02): hasta tres capturas por reporte.
 * El archivo va a MinIO y en la base de datos queda solo la clave.
 */
@Service
public class CapturaService {

    public static final int MAXIMO_POR_REPORTE = 3;

    private static final List<String> TIPOS_PERMITIDOS =
            List.of("image/png", "image/jpeg", "image/gif", "image/webp");

    private final TiqueteRepository tiqueteRepository;
    private final CapturaRepository capturaRepository;
    private final AlmacenCapturas almacen;

    public CapturaService(TiqueteRepository tiqueteRepository, CapturaRepository capturaRepository,
            AlmacenCapturas almacen) {
        this.tiqueteRepository = tiqueteRepository;
        this.capturaRepository = capturaRepository;
        this.almacen = almacen;
    }

    /** Adjunta una captura. soloDe: nombre del solicitante, o null si es agente. */
    @Transactional
    public CapturaResponse adjuntar(Long numero, MultipartFile archivo, String soloDe) {
        Tiquete tiquete = buscarTiquete(numero, soloDe);

        if (archivo == null || archivo.isEmpty()) {
            throw new CapturaInvalidaException("Debe enviar un archivo");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !TIPOS_PERMITIDOS.contains(tipo)) {
            throw new CapturaInvalidaException("Solo se permiten imágenes PNG, JPG, GIF o WEBP");
        }
        if (capturaRepository.countByTiqueteId(numero) >= MAXIMO_POR_REPORTE) {
            throw new LimiteDeCapturasException(
                    "El reporte " + numero + " ya tiene " + MAXIMO_POR_REPORTE + " capturas");
        }

        String clave = "tiquete-" + numero + "/" + UUID.randomUUID() + extension(tipo);
        almacen.guardar(clave, leerBytes(archivo), tipo);

        String nombre = archivo.getOriginalFilename() == null ? "captura" : archivo.getOriginalFilename();
        Captura captura = new Captura(tiquete, clave, nombre, tipo, archivo.getSize(), LocalDateTime.now());
        return CapturaResponse.desde(capturaRepository.save(captura));
    }

    @Transactional(readOnly = true)
    public List<CapturaResponse> listar(Long numero, String soloDe) {
        buscarTiquete(numero, soloDe);
        List<CapturaResponse> respuesta = new ArrayList<>();
        for (Captura captura : capturaRepository.findByTiqueteIdOrderByIdAsc(numero)) {
            respuesta.add(CapturaResponse.desde(captura));
        }
        return respuesta;
    }

    /** Datos de la captura para la descarga (el archivo se lee aparte con leerArchivo). */
    @Transactional(readOnly = true)
    public Captura buscarCaptura(Long numero, Long idCaptura, String soloDe) {
        buscarTiquete(numero, soloDe);
        return capturaRepository.findByIdAndTiqueteId(idCaptura, numero)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El reporte " + numero + " no tiene la captura " + idCaptura));
    }

    public byte[] leerArchivo(Captura captura) {
        return almacen.leer(captura.getClave());
    }

    private Tiquete buscarTiquete(Long numero, String soloDe) {
        Tiquete tiquete = tiqueteRepository.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));
        // SCRUM-34: el solicitante solo trabaja con sus propios reportes
        if (soloDe != null && !soloDe.equals(tiquete.getSolicitante())) {
            throw new AccesoDenegadoException("El reporte " + numero + " no es tuyo");
        }
        return tiquete;
    }

    private byte[] leerBytes(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException ex) {
            throw new CapturaInvalidaException("No se pudo leer el archivo");
        }
    }

    private String extension(String tipo) {
        if (tipo.equals("image/png")) {
            return ".png";
        }
        if (tipo.equals("image/jpeg")) {
            return ".jpg";
        }
        if (tipo.equals("image/gif")) {
            return ".gif";
        }
        return ".webp";
    }
}
