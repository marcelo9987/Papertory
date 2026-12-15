package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.auth.RespuestaLoginDTO;
import org.marcesoft.backend.papertory.dto.auth.SolicitudLoginDTO;
import org.marcesoft.backend.papertory.fachada.FachadaAutenticacion;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inicio de sesión y emisión de tokens JWT. Ruta pública.
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionControlador {

    private final FachadaAutenticacion fachadaAutenticacion;

    public AutenticacionControlador(FachadaAutenticacion fachadaAutenticacion) {
        this.fachadaAutenticacion = fachadaAutenticacion;
    }

    @PostMapping("/login")
    public RespuestaLoginDTO login(@Valid @RequestBody SolicitudLoginDTO solicitud) {
        return fachadaAutenticacion.autenticar(solicitud);
    }
}
