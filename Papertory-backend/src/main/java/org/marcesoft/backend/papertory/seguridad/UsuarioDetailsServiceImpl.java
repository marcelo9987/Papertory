package org.marcesoft.backend.papertory.seguridad;

import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga de identidades para Spring Security a partir de {@link UsuarioDAO}.
 */
@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuarioDAO usuarioDAO;

    public UsuarioDetailsServiceImpl(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioDAO.buscarPorCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe ningún usuario con el correo: " + correo));
        return new UsuarioPrincipal(usuario);
    }
}
