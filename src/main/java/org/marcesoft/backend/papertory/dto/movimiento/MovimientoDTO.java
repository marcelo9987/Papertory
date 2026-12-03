package org.marcesoft.backend.papertory.dto.movimiento;

import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;

import java.time.LocalDate;

/**
 * Representación de un movimiento inmutable registrado en el historial.
 */
public record MovimientoDTO(
        Long idMovimiento,
        Long idExistencia,
        Long idProducto,
        String codigoProducto,
        Long idEvento,
        String nombreEvento,
        Long idUsuario,
        String nombreUsuario,
        LocalDate fecha,
        Integer cantidad,
        TipoMovimiento tipo
) {
}
