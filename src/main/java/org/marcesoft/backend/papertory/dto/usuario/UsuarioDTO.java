package org.marcesoft.backend.papertory.dto.usuario;

import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;

/**
 * Representación pública de un usuario (sin exponer el hash de contraseña).
 */
public record UsuarioDTO(
        Long idUsuario,
        String nombre,
        String correo,
        RolUsuario rol,
        boolean activo
) {
}
