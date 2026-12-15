package org.marcesoft.backend.papertory.dto.existencia;

import java.time.LocalDate;

/**
 * Representación de una existencia con su saldo actual calculado desde {@code v_existencia_stock}.
 */
public record ExistenciaDTO(
        Long idExistencia,
        Long idProducto,
        String codigoProducto,
        String nombreProducto,
        Long idLocalizacion,
        String nombreLocalizacion,
        Long idProveedor,
        String nombreProveedor,
        LocalDate fechaEntrada,
        LocalDate fechaApertura,
        Integer cantidadInicial,
        Long cantidadActual
) {
}
