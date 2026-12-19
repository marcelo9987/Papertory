package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.usuario.ActualizarUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.CambiarContrasenaDTO;
import org.marcesoft.backend.papertory.dto.usuario.CrearUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.UsuarioDTO;

import java.util.List;

/**
 * Fachada de gestión de usuarios y ciclo de vida de identidades.
 */
public interface FachadaUsuario {

    UsuarioDTO crear(@Valid CrearUsuarioDTO dto);

    UsuarioDTO obtenerPorId(Long idUsuario);

    UsuarioDTO obtenerPorCorreo(String correo);

    List<UsuarioDTO> listarTodos();

    List<UsuarioDTO> listarActivos();

    UsuarioDTO actualizar(Long idUsuario, @Valid ActualizarUsuarioDTO dto);

    /**
     * Si el usuario no tiene movimientos asociados, lo elimina físicamente.
     * Si posee historial, lo desactiva y anonimiza preservando el rastro de auditoría.
     */
    void eliminarOAnonimizar(Long idUsuario);

    /**
     * Cambia la contraseña del usuario autenticado, comprobando antes la actual.
     * Disponible para cualquier rol.
     */
    void cambiarContrasenaPropia(@Valid CambiarContrasenaDTO dto);
}
