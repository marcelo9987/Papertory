package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.dto.usuario.ActualizarUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.CambiarContrasenaDTO;
import org.marcesoft.backend.papertory.dto.usuario.CrearUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.UsuarioDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaUsuario;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.seguridad.UsuarioPrincipal;
import org.marcesoft.backend.papertory.validacion.ReglasContrasena;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Implementación de {@link FachadaUsuario} con hashing BCrypt, control RBAC
 * y anonimización de usuarios con historial de movimientos.
 */
@Service
@Validated
@PreAuthorize("hasRole('ADMIN')")
public class FachadaUsuarioImpl implements FachadaUsuario {

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;

    public FachadaUsuarioImpl(UsuarioDAO usuarioDAO, PasswordEncoder passwordEncoder) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioDTO crear(CrearUsuarioDTO dto) {
        String correoNormalizado = dto.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioDAO.existePorCorreo(correoNormalizado)) {
            throw new ConflictoEstadoExcepcion(
                    "Ya existe un usuario registrado con el correo: " + correoNormalizado);
        }

        Usuario usuario = new Usuario(
                dto.nombre().trim(),
                correoNormalizado,
                passwordEncoder.encode(dto.contrasena()),
                dto.rol()
        );
        return aDTO(usuarioDAO.guardar(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO obtenerPorId(Long idUsuario) {
        return aDTO(buscarEntidad(idUsuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO obtenerPorCorreo(String correo) {
        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioDAO.buscarPorCorreo(correoNormalizado)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Usuario no encontrado con correo: " + correoNormalizado));
        return aDTO(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarTodos() {
        return usuarioDAO.listarTodos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarActivos() {
        return usuarioDAO.listarActivos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional
    public UsuarioDTO actualizar(Long idUsuario, ActualizarUsuarioDTO dto) {
        Usuario usuario = buscarEntidad(idUsuario);
        String correoNormalizado = dto.correo().trim().toLowerCase(Locale.ROOT);

        if (usuarioDAO.existePorCorreoExcluyendoId(correoNormalizado, idUsuario)) {
            throw new ConflictoEstadoExcepcion(
                    "Ya existe otro usuario registrado con el correo: " + correoNormalizado);
        }

        if (esUsuarioAutenticado(idUsuario) && (dto.rol() != RolUsuario.ADMIN || !dto.activo())) {
            throw new ReglaNegocioExcepcion(
                    "No puedes quitarte el rol de administrador ni desactivar tu propia cuenta");
        }

        usuario.setNombre(dto.nombre().trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setRol(dto.rol());
        usuario.setActivo(dto.activo());

        if (dto.nuevaContrasena() != null && !dto.nuevaContrasena().isBlank()) {
            usuario.setContrasena(passwordEncoder.encode(dto.nuevaContrasena()));
        }

        return aDTO(usuarioDAO.guardar(usuario));
    }

    @Override
    @Transactional
    public void eliminarOAnonimizar(Long idUsuario) {
        Usuario usuario = buscarEntidad(idUsuario);
        if (esUsuarioAutenticado(idUsuario)) {
            throw new ReglaNegocioExcepcion("No puedes eliminar tu propia cuenta");
        }
        if (!usuarioDAO.tieneMovimientos(idUsuario)) {
            usuarioDAO.eliminar(usuario);
            return;
        }

        usuario.setActivo(Boolean.FALSE);
        usuario.setNombre("Usuario anonimizado " + idUsuario);
        usuario.setCorreo("anonimizado+" + idUsuario + "@invalid.example");
        usuario.setContrasena(passwordEncoder.encode(UUID.randomUUID().toString()));
        usuarioDAO.guardar(usuario);
    }

    /**
     * El usuario se toma de la sesión, nunca de la petición: así cada uno solo puede cambiar la suya.
     * Una contraseña actual incorrecta devuelve 400 y no 401, para que el front no cierre la sesión.
     */
    @Override
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void cambiarContrasenaPropia(CambiarContrasenaDTO dto) {
        Usuario usuario = buscarEntidad(idUsuarioAutenticado());

        // Una contraseña de más de 72 bytes no puede ser la guardada (y BCrypt fallaría al compararla)
        if (ReglasContrasena.superaMaximoBytes(dto.contrasenaActual())
                || !passwordEncoder.matches(dto.contrasenaActual(), usuario.getContrasena())) {
            throw new ReglaNegocioExcepcion("La contraseña actual no es correcta");
        }
        if (dto.nuevaContrasena().equals(dto.contrasenaActual())) {
            throw new ReglaNegocioExcepcion("La nueva contraseña debe ser distinta de la actual");
        }

        usuario.setContrasena(passwordEncoder.encode(dto.nuevaContrasena()));
        usuarioDAO.guardar(usuario);
    }

    private Long idUsuarioAutenticado() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioPrincipal principal) {
            return principal.getIdUsuario();
        }
        throw new AccessDeniedException("No hay un usuario autenticado");
    }

    /**
     * Indica si el usuario es quien hace la petición. Impide que un administrador se elimine,
     * se desactive o se quite el rol a sí mismo: como solo un administrador activo puede hacer
     * esos cambios, así nunca se queda el sistema sin administradores.
     */
    private boolean esUsuarioAutenticado(Long idUsuario) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion != null
                && autenticacion.getPrincipal() instanceof UsuarioPrincipal principal
                && idUsuario.equals(principal.getIdUsuario());
    }

    private Usuario buscarEntidad(Long idUsuario) {
        return usuarioDAO.buscarPorId(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Usuario no encontrado con id: " + idUsuario));
    }

    private UsuarioDTO aDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.estaActivo()
        );
    }
}
