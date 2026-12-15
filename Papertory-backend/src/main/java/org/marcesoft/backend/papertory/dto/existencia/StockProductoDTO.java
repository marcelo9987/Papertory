package org.marcesoft.backend.papertory.dto.existencia;

/**
 * Saldo total de un producto: suma de {@code cantidad_actual} de todas sus existencias.
 */
public record StockProductoDTO(
        Long idProducto,
        long cantidadTotal
) {
}
