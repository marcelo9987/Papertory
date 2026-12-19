package org.marcesoft.backend.papertory.config;

import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.validacion.ReglasContrasena;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Crea el primer administrador al arrancar si la tabla {@code usuario} está vacía y se han definido
 * {@code PAPERTORY_ADMIN_CORREO} y {@code PAPERTORY_ADMIN_CONTRASENA}.
 * <p>
 * Usa el DAO directamente porque {@code FachadaUsuario.crear} exige {@code ROLE_ADMIN},
 * que nadie puede tener todavía. Si ya existe algún usuario, no hace nada.
 */
@Component
public class InicializadorAdministrador implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(InicializadorAdministrador.class);

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;
    private final String nombre;
    private final String correo;
    private final String contrasena;

    public InicializadorAdministrador(UsuarioDAO usuarioDAO,
                                      PasswordEncoder passwordEncoder,
                                      @Value("${papertory.admin-inicial.nombre:Administrador}") String nombre,
                                      @Value("${papertory.admin-inicial.correo:}") String correo,
                                      @Value("${papertory.admin-inicial.contrasena:}") String contrasena) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (correo.isBlank() || contrasena.isBlank()) {
            return;
        }
        if (!usuarioDAO.listarTodos().isEmpty()) {
            LOG.debug("Ya existen usuarios: no se crea el administrador inicial");
            return;
        }
        if (contrasena.length() < ReglasContrasena.MINIMO_CARACTERES) {
            throw new IllegalStateException("PAPERTORY_ADMIN_CONTRASENA debe tener al menos "
                    + ReglasContrasena.MINIMO_CARACTERES + " caracteres");
        }
        if (ReglasContrasena.superaMaximoBytes(contrasena)) {
            throw new IllegalStateException("PAPERTORY_ADMIN_CONTRASENA no puede ocupar más de "
                    + ReglasContrasena.MAXIMO_BYTES + " bytes (máximo de BCrypt)");
        }

        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        usuarioDAO.guardar(new Usuario(nombre.trim(), correoNormalizado,
                passwordEncoder.encode(contrasena), RolUsuario.ADMIN));
        LOG.info("Creado el administrador inicial {}. Elimina PAPERTORY_ADMIN_CONTRASENA del entorno.",
                correoNormalizado);
    }
}
