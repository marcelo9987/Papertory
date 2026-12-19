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
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 254, message = "El correo no puede superar los 254 caracteres")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = ReglasContrasena.MINIMO_CARACTERES,
                message = "La contraseña debe tener al menos " + ReglasContrasena.MINIMO_CARACTERES + " caracteres")
        @MaximoBytesContrasena
        String contrasena,

        @NotNull(message = "El rol es obligatorio")
        RolUsuario rol
) {
}
