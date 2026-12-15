package org.marcesoft.backend.papertory.dto.informe;

/**
 * Saldo de un producto dentro de una localización concreta.
 */
public record StockProductoEnLocalizacionDTO(
        Long idProducto,
        String codigo,
        String nombre,
        long cantidad,
        long existencias
) {
}
