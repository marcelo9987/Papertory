package org.marcesoft.backend.papertory.dto.informe;

/**
 * Saldo de un producto en una localización.
 */
public record StockEnLocalizacionDTO(
        Long idLocalizacion,
        String nombreLocalizacion,
        long cantidad,
        long existencias
) {
}
