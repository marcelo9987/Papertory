package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.dto.auth.RespuestaLoginDTO;
import org.marcesoft.backend.papertory.dto.auth.SolicitudLoginDTO;
import org.marcesoft.backend.papertory.excepcion.AutenticacionExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaAutenticacion;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.marcesoft.backend.papertory.seguridad.JwtServicio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;

/**
 * Implementación de {@link FachadaAutenticacion}.
 */
@Service
@Validated
public class FachadaAutenticacionImpl implements FachadaAutenticacion {

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;
    private final JwtServicio jwtServicio;

    public FachadaAutenticacionImpl(UsuarioDAO usuarioDAO,
                                    PasswordEncoder passwordEncoder,
                                    JwtServicio jwtServicio) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
        this.jwtServicio = jwtServicio;
    }

    @Override
    @Transactional(readOnly = true)
    public RespuestaLoginDTO autenticar(SolicitudLoginDTO solicitud) {
        String correoNormalizado = solicitud.correo().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioDAO.buscarPorCorreo(correoNormalizado)
                .orElseThrow(() -> new AutenticacionExcepcion("auth.credenciales"));

        if (!usuario.estaActivo()) {
            throw new AutenticacionExcepcion("auth.cuenta-desactivada");
        }

        if (!passwordEncoder.matches(solicitud.contrasena(), usuario.getContrasena())) {
            throw new AutenticacionExcepcion("auth.credenciales");
        }

        String token = jwtServicio.generarToken(usuario);
        return new RespuestaLoginDTO(
                token,
                "Bearer",
                jwtServicio.getExpiracionMs(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol()
        );
    }
}
