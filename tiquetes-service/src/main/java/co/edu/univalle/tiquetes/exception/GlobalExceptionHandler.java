package co.edu.univalle.tiquetes.exception;

import co.edu.univalle.tiquetes.auditoria.RegistroRechazos;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import co.edu.univalle.tiquetes.almacen.AlmacenNoDisponibleException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final RegistroRechazos registroRechazos;

    public GlobalExceptionHandler(RegistroRechazos registroRechazos) {
        this.registroRechazos = registroRechazos;
    }

    @ExceptionHandler(PlazosNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> plazosNoDisponible(PlazosNoDisponibleException ex) {
        return construir(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> recursoNoEncontrado(RecursoNoEncontradoException ex) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(CapturaInvalidaException.class)
    public ResponseEntity<ErrorResponse> capturaInvalida(CapturaInvalidaException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(LimiteDeCapturasException.class)
    public ResponseEntity<ErrorResponse> limiteDeCapturas(LimiteDeCapturasException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(AlmacenNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> almacenNoDisponible(AlmacenNoDisponibleException ex) {
        return construir(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> archivoMuyGrande(MaxUploadSizeExceededException ex) {
        return construir(HttpStatus.PAYLOAD_TOO_LARGE, "La captura no puede pasar de 5 MB");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> faltaArchivo(MissingServletRequestPartException ex) {
        return construir(HttpStatus.BAD_REQUEST, "Debe enviar el archivo en el campo 'archivo'");
    }

    /**
     * SCRUM-35 (RQ-03): el rechazo queda registrado y la respuesta usa un mensaje
     * general, sin ningún dato del reporte que se intentó ver.
     */
    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorResponse> accesoDenegado(AccesoDenegadoException ex,
            HttpServletRequest peticion, Principal usuario) {
        registroRechazos.registrar(peticion, usuario == null ? null : usuario.getName(), 403);
        return construir(HttpStatus.FORBIDDEN, "No tienes permiso para acceder a este recurso");
    }

    @ExceptionHandler(ReaperturaInvalidaException.class)
    public ResponseEntity<ErrorResponse> reaperturaInvalida(ReaperturaInvalidaException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(CambioDeEstadoInvalidoException.class)
    public ResponseEntity<ErrorResponse> cambioDeEstadoInvalido(CambioDeEstadoInvalidoException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(AsignacionInvalidaException.class)
    public ResponseEntity<ErrorResponse> asignacionInvalida(AsignacionInvalidaException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> argumentoInvalido(IllegalArgumentException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(MethodArgumentNotValidException ex) {
        String mensaje = "Datos inválidos";
        FieldError primerError = ex.getBindingResult().getFieldError();
        if (primerError != null && primerError.getDefaultMessage() != null) {
            mensaje = primerError.getDefaultMessage();
        }
        return construir(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> cuerpoIlegible(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> peticionInvalida(MissingServletRequestParameterException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> tipoParametroInvalido(MethodArgumentTypeMismatchException ex) {
        return construir(HttpStatus.BAD_REQUEST, "Valor inválido para el parámetro '" + ex.getName() + "'");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> ordenInvalido(PropertyReferenceException ex) {
        return construir(HttpStatus.BAD_REQUEST, "Campo de ordenamiento inválido: " + ex.getPropertyName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoSoportado(HttpRequestMethodNotSupportedException ex) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaNoEncontrada(NoResourceFoundException ex) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> general(Exception ex) {
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<ErrorResponse> construir(HttpStatus estado, String mensaje) {
        ErrorResponse cuerpo = new ErrorResponse(estado.value(), estado.getReasonPhrase(), mensaje);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
