package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.marcesoft.backend.papertory.excepcion.AutenticacionExcepcion;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoExcepcion ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ConflictoEstadoExcepcion.class)
    public ProblemDetail manejarConflicto(ConflictoEstadoExcepcion ex) {
        return problema(HttpStatus.CONFLICT, "Conflicto de estado", ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioExcepcion.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioExcepcion ex) {
        return problema(HttpStatus.BAD_REQUEST, "Regla de negocio incumplida", ex.getMessage());
    }

    @ExceptionHandler(AutenticacionExcepcion.class)
    public ProblemDetail manejarAutenticacion(AutenticacionExcepcion ex) {
        return problema(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage());
    }

    /**
     * Denegaciones de {@code @PreAuthorize} en las fachadas (incluye {@code AuthorizationDeniedException}).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail manejarAccesoDenegado(AccessDeniedException ex) {
        return problema(HttpStatus.FORBIDDEN, "Acceso denegado",
                "No tiene permisos para realizar esta operación");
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
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Datos no válidos",
                "La solicitud contiene datos no válidos");
        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoArgumento(MethodArgumentTypeMismatchException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Parámetro no válido",
                "Valor no válido para el parámetro '" + ex.getName() + "': " + ex.getValue());
    }

    /**
     * Última barrera ante violaciones de restricciones de PostgreSQL no anticipadas por las fachadas.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridad(DataIntegrityViolationException ex) {
        LOG.warn("Violación de integridad no controlada: {}", ex.getMostSpecificCause().getMessage());
        return problema(HttpStatus.CONFLICT, "Conflicto de integridad",
                "La operación incumple una restricción de integridad de la base de datos");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarInesperado(Exception ex) {
        LOG.error("Error no controlado", ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "Se ha producido un error inesperado");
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

        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Datos no válidos",
                "La solicitud contiene datos no válidos");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    private static ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }

    private static String ultimoNodo(String ruta) {
        int punto = ruta.lastIndexOf('.');
        return punto >= 0 ? ruta.substring(punto + 1) : ruta;
    }
}
