package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.auth.RespuestaLoginDTO;
import org.marcesoft.backend.papertory.dto.auth.SolicitudLoginDTO;

/**
 * Fachada de autenticación y emisión de tokens JWT.
 */
public interface FachadaAutenticacion {

    RespuestaLoginDTO autenticar(@Valid SolicitudLoginDTO solicitud);
}
