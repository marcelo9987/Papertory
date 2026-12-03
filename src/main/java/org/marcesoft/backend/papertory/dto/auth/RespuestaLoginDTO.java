package org.marcesoft.backend.papertory.dto.auth;

import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;

/**
 * Respuesta de autenticación con el token JWT generado y los datos básicos del usuario.
 */
public record RespuestaLoginDTO(
        String token,
        String tipoToken,
        long expiraEnMs,
        Long idUsuario,
        String nombre,
        String correo,
        RolUsuario rol
) {
}
