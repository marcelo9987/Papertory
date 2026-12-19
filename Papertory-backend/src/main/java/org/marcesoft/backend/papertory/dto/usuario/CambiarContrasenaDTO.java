package org.marcesoft.backend.papertory.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.marcesoft.backend.papertory.validacion.MaximoBytesContrasena;
import org.marcesoft.backend.papertory.validacion.ReglasContrasena;

/**
 * Cambio de la contraseña propia: se exige la actual para que nadie pueda cambiarla
 * con una sesión abierta ajena.
 */
public record CambiarContrasenaDTO(
        @NotBlank(message = "La contraseña actual es obligatoria")
        String contrasenaActual,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = ReglasContrasena.MINIMO_CARACTERES,
                message = "La contraseña debe tener al menos " + ReglasContrasena.MINIMO_CARACTERES + " caracteres")
        @MaximoBytesContrasena
        String nuevaContrasena
) {
}
