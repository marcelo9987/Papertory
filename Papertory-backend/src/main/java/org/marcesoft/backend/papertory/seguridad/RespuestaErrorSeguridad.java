package org.marcesoft.backend.papertory.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.net.URI;
import java.util.Locale;

/**
 * Respuestas {@code 401} y {@code 403} en formato {@link ProblemDetail} para los errores
 * detectados por la cadena de filtros de Spring Security (antes de llegar a los controladores).
 */
@Component
public class RespuestaErrorSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final MessageSource mensajes;
    // Estos errores se producen en los filtros, antes de que Spring MVC fije el idioma de la petición
    private final LocaleResolver resolutorIdioma;

    public RespuestaErrorSeguridad(ObjectMapper objectMapper, MessageSource mensajes, LocaleResolver resolutorIdioma) {
        this.objectMapper = objectMapper;
        this.mensajes = mensajes;
        this.resolutorIdioma = resolutorIdioma;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        escribir(request, response, HttpStatus.UNAUTHORIZED, "titulo.no-autenticado", "detalle.token-requerido");
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        escribir(request, response, HttpStatus.FORBIDDEN, "titulo.acceso-denegado", "detalle.acceso-denegado");
    }

    private void escribir(HttpServletRequest request,
                          HttpServletResponse response,
                          HttpStatus estado,
                          String claveTitulo,
                          String claveDetalle) throws IOException {
        Locale idioma = resolutorIdioma.resolveLocale(request);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado,
                mensajes.getMessage(claveDetalle, null, claveDetalle, idioma));
        problema.setTitle(mensajes.getMessage(claveTitulo, null, claveTitulo, idioma));
        problema.setInstance(URI.create(request.getRequestURI()));

        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), problema);
    }
}
