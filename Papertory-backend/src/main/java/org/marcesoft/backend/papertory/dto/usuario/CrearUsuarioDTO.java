package org.marcesoft.backend.papertory.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.validacion.MaximoBytesContrasena;
import org.marcesoft.backend.papertory.validacion.ReglasContrasena;

/**
 * Datos para crear un nuevo usuario.
 */
public record CrearUsuarioDTO(
        @NotBlank(message = "{validacion.nombre.obligatorio}")
        @Size(max = 100, message = "{validacion.nombre.largo}")
        String nombre,

        @NotBlank(message = "{validacion.correo.obligatorio}")
        @Email(message = "{validacion.correo.formato}")
        @Size(max = 254, message = "{validacion.correo.largo}")
        String correo,

        @NotBlank(message = "{validacion.contrasena.obligatoria}")
        @Size(min = ReglasContrasena.MINIMO_CARACTERES,
                message = "{validacion.contrasena.minimo}")
        @MaximoBytesContrasena
        String contrasena,

        @NotNull(message = "{validacion.rol.obligatorio}")
        RolUsuario rol
) {
}
