package org.marcesoft.backend.papertory.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Solicitud de inicio de sesión mediante correo y contraseña.
 */
public record SolicitudLoginDTO(
        @NotBlank(message = "{validacion.correo.obligatorio}")
        @Email(message = "{validacion.correo.formato}")
        String correo,

        @NotBlank(message = "{validacion.contrasena.obligatoria}")
        String contrasena
) {
}
