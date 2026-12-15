package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarAjusteMovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarMovimientoDTO;
import org.marcesoft.backend.papertory.fachada.FachadaMovimiento;
import org.marcesoft.backend.papertory.seguridad.UsuarioPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Registro inmutable de movimientos de stock. No hay {@code PUT} ni {@code DELETE}:
 * los errores se corrigen con ajustes ({@code POST /api/movimientos/ajustes}).
 * <p>
 * El usuario que registra el movimiento se toma siempre del token JWT, nunca del cuerpo.
 */
@RestController
@RequestMapping(MovimientoControlador.RUTA)
public class MovimientoControlador {

    static final String RUTA = "/api/movimientos";

    private final FachadaMovimiento fachadaMovimiento;

    public MovimientoControlador(FachadaMovimiento fachadaMovimiento) {
        this.fachadaMovimiento = fachadaMovimiento;
    }

    /**
     * Filtros opcionales (excluyentes): {@code ?idExistencia=}, {@code ?idEvento=} o {@code ?idUsuario=}.
     */
    @GetMapping
    public List<MovimientoDTO> listar(@RequestParam(required = false) Long idExistencia,
                                      @RequestParam(required = false) Long idEvento,
                                      @RequestParam(required = false) Long idUsuario) {
        Respuestas.comoMaximoUnFiltro(idExistencia, idEvento, idUsuario);
        if (idExistencia != null) {
            return fachadaMovimiento.listarPorExistencia(idExistencia);
        }
        if (idEvento != null) {
            return fachadaMovimiento.listarPorEvento(idEvento);
        }
        if (idUsuario != null) {
            return fachadaMovimiento.listarPorUsuario(idUsuario);
        }
        return fachadaMovimiento.listarTodos();
    }

    @GetMapping("/{id}")
    public MovimientoDTO obtener(@PathVariable Long id) {
        return fachadaMovimiento.obtenerPorId(id);
    }

    /**
     * Registra una salida, devolución, pérdida o ajuste sobre una existencia.
     * Responde {@code 409} si el saldo resultante fuese negativo.
     */
    @PostMapping
    public ResponseEntity<MovimientoDTO> registrar(@Valid @RequestBody RegistrarMovimientoDTO dto,
                                                   @AuthenticationPrincipal UsuarioPrincipal principal) {
        MovimientoDTO creado = fachadaMovimiento.registrarMovimiento(dto, principal.getIdUsuario());
        return Respuestas.creado(RUTA, creado.idMovimiento(), creado);
    }

    /**
     * Registra un ajuste que corrige un movimiento previo, heredando su existencia y su evento.
     */
    @PostMapping("/ajustes")
    public ResponseEntity<MovimientoDTO> registrarAjuste(@Valid @RequestBody RegistrarAjusteMovimientoDTO dto,
                                                         @AuthenticationPrincipal UsuarioPrincipal principal) {
        MovimientoDTO creado = fachadaMovimiento.registrarAjusteSobreMovimiento(dto, principal.getIdUsuario());
        return Respuestas.creado(RUTA, creado.idMovimiento(), creado);
    }
}
