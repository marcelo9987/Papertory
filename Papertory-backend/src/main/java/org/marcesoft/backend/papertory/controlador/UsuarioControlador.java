package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.usuario.ActualizarUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.CambiarContrasenaDTO;
import org.marcesoft.backend.papertory.dto.usuario.CrearUsuarioDTO;
import org.marcesoft.backend.papertory.dto.usuario.UsuarioDTO;
import org.marcesoft.backend.papertory.fachada.FachadaMovimiento;
import org.marcesoft.backend.papertory.fachada.FachadaUsuario;
import org.marcesoft.backend.papertory.seguridad.UsuarioPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Gestión de usuarios (solo administradores, salvo {@code /yo}).
 */
@RestController
@RequestMapping(UsuarioControlador.RUTA)
public class UsuarioControlador {

    static final String RUTA = "/api/usuarios";

    private final FachadaUsuario fachadaUsuario;
    private final FachadaMovimiento fachadaMovimiento;

    public UsuarioControlador(FachadaUsuario fachadaUsuario, FachadaMovimiento fachadaMovimiento) {
        this.fachadaUsuario = fachadaUsuario;
        this.fachadaMovimiento = fachadaMovimiento;
    }

    /**
     * Datos del usuario autenticado, accesible para cualquier rol.
     * Se construye desde el token para no requerir permisos de administración.
     */
    @GetMapping("/yo")
    public UsuarioDTO yo(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return new UsuarioDTO(principal.getIdUsuario(), principal.getNombre(), principal.getUsername(),
                principal.getRol(), principal.isEnabled());
    }

    /**
     * Cambio de la contraseña propia, accesible para cualquier rol.
     */
    @PutMapping("/yo/contrasena")
    public ResponseEntity<Void> cambiarContrasena(@Valid @RequestBody CambiarContrasenaDTO dto) {
        fachadaUsuario.cambiarContrasenaPropia(dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<UsuarioDTO> listar(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return soloActivos ? fachadaUsuario.listarActivos() : fachadaUsuario.listarTodos();
    }

    @GetMapping("/{id}")
    public UsuarioDTO obtener(@PathVariable Long id) {
        return fachadaUsuario.obtenerPorId(id);
    }

    @GetMapping("/{id}/movimientos")
    public List<MovimientoDTO> movimientos(@PathVariable Long id) {
        // Se comprueba primero el usuario: la fachada de usuarios exige ROLE_ADMIN y devuelve 404 si no existe.
        fachadaUsuario.obtenerPorId(id);
        return fachadaMovimiento.listarPorUsuario(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody CrearUsuarioDTO dto) {
        UsuarioDTO creado = fachadaUsuario.crear(dto);
        return Respuestas.creado(RUTA, creado.idUsuario(), creado);
    }

    @PutMapping("/{id}")
    public UsuarioDTO actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuarioDTO dto) {
        return fachadaUsuario.actualizar(id, dto);
    }

    /**
     * Elimina el usuario o, si tiene movimientos, lo desactiva y anonimiza.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fachadaUsuario.eliminarOAnonimizar(id);
        return ResponseEntity.noContent().build();
    }
}
