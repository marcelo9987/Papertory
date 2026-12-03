package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Usuario}.
 */
public interface UsuarioDAO {

    Usuario guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(Long idUsuario);

    Optional<Usuario> buscarPorCorreo(String correo);

    boolean existePorCorreo(String correo);

    boolean existePorCorreoExcluyendoId(String correo, Long idUsuario);

    List<Usuario> listarTodos();

    List<Usuario> listarActivos();

    boolean tieneMovimientos(Long idUsuario);

    void eliminar(Usuario usuario);
}
