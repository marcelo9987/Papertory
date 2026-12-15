package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarAjusteMovimientoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.RegistrarMovimientoDTO;

import java.util.List;

/**
 * Fachada transaccional para el registro inmutable de movimientos de inventario.
 */
public interface FachadaMovimiento {

    MovimientoDTO registrarMovimiento(@Valid RegistrarMovimientoDTO dto, Long idUsuario);

    /**
     * Registra un movimiento de ajuste ({@code ajuste_entrada} o {@code ajuste_salida})
     * para compensar un error en un movimiento previo, heredando automáticamente su existencia
     * y su evento (si el movimiento original tiene uno asociado).
     */
    MovimientoDTO registrarAjusteSobreMovimiento(@Valid RegistrarAjusteMovimientoDTO dto, Long idUsuario);

    MovimientoDTO obtenerPorId(Long idMovimiento);

    List<MovimientoDTO> listarPorExistencia(Long idExistencia);

    List<MovimientoDTO> listarPorEvento(Long idEvento);

    List<MovimientoDTO> listarPorUsuario(Long idUsuario);

    List<MovimientoDTO> listarTodos();
}
