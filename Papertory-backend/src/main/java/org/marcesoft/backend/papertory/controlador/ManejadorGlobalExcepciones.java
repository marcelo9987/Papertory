package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.marcesoft.backend.papertory.excepcion.AutenticacionExcepcion;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.PapertoryExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce las excepciones de dominio, validación y seguridad a respuestas HTTP
 * con cuerpo {@link ProblemDetail} (RFC 9457, {@code application/problem+json}).
 * <p>
 * Los errores de validación incluyen la propiedad {@code errores}: un mapa campo → mensaje.
 * <p>
 * Los textos salen de {@code messages*.properties} en el idioma de la cabecera {@code Accept-Language}
 * (ver {@code IdiomaConfig}). Los de validación ya llegan traducidos: Bean Validation los resuelve con
 * el mismo {@link MessageSource} y el mismo idioma.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    private final MessageSource mensajes;

    public ManejadorGlobalExcepciones(MessageSource mensajes) {
        this.mensajes = mensajes;
    }

    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoExcepcion ex) {
        return problema(HttpStatus.NOT_FOUND, "titulo.no-encontrado", ex);
    }

    @ExceptionHandler(ConflictoEstadoExcepcion.class)
    public ProblemDetail manejarConflicto(ConflictoEstadoExcepcion ex) {
        return problema(HttpStatus.CONFLICT, "titulo.conflicto", ex);
    }

    @ExceptionHandler(ReglaNegocioExcepcion.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioExcepcion ex) {
        return problema(HttpStatus.BAD_REQUEST, "titulo.regla-negocio", ex);
    }

    @ExceptionHandler(AutenticacionExcepcion.class)
    public ProblemDetail manejarAutenticacion(AutenticacionExcepcion ex) {
        return problema(HttpStatus.UNAUTHORIZED, "titulo.no-autenticado", ex);
    }

    /**
     * Denegaciones de {@code @PreAuthorize} en las fachadas (incluye {@code AuthorizationDeniedException}).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail manejarAccesoDenegado(AccessDeniedException ex) {
        return problema(HttpStatus.FORBIDDEN, "titulo.acceso-denegado", "detalle.acceso-denegado");
    }

    /**
     * Validación de parámetros en las fachadas ({@code @Validated} + {@code @Valid}).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail manejarRestriccion(ConstraintViolationException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (ConstraintViolation<?> violacion : ex.getConstraintViolations()) {
            errores.putIfAbsent(ultimoNodo(violacion.getPropertyPath().toString()), violacion.getMessage());
        }
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST,
                "titulo.datos-no-validos", "detalle.datos-no-validos");
        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoArgumento(MethodArgumentTypeMismatchException ex) {
        return problema(HttpStatus.BAD_REQUEST, "titulo.parametro-no-valido", "detalle.parametro-no-valido",
                ex.getName(), String.valueOf(ex.getValue()));
    }

    /**
     * Última barrera ante violaciones de restricciones de PostgreSQL no anticipadas por las fachadas.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridad(DataIntegrityViolationException ex) {
        LOG.warn("Violación de integridad no controlada: {}", ex.getMostSpecificCause().getMessage());
        return problema(HttpStatus.CONFLICT, "titulo.integridad", "detalle.integridad");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarInesperado(Exception ex) {
        LOG.error("Error no controlado", ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "titulo.error-interno", "detalle.error-interno");
    }

    /**
     * Validación de {@code @Valid @RequestBody} en los controladores.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(@NonNull MethodArgumentNotValidException ex,
                                                                  @NonNull HttpHeaders headers,
                                                                  @NonNull HttpStatusCode status,
                                                                  @NonNull WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> errores.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));

        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST,
                "titulo.datos-no-validos", "detalle.datos-no-validos");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    private ProblemDetail problema(HttpStatus estado, String claveTitulo, PapertoryExcepcion ex) {
        return problema(estado, claveTitulo, ex.getClave(), ex.getArgumentos());
    }

    private ProblemDetail problema(HttpStatus estado, String claveTitulo, String claveDetalle, Object... argumentos) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, texto(claveDetalle, argumentos));
        problema.setTitle(texto(claveTitulo));
        return problema;
    }

    /**
     * Texto de la clave en el idioma de la petición. Si faltase la clave se devuelve ella misma:
     * mejor un mensaje feo que un error 500 al construir otro error.
     */
    private String texto(String clave, Object... argumentos) {
        return mensajes.getMessage(clave, argumentos, clave, LocaleContextHolder.getLocale());
    }

    private static String ultimoNodo(String ruta) {
        int punto = ruta.lastIndexOf('.');
        return punto >= 0 ? ruta.substring(punto + 1) : ruta;
    }
}
