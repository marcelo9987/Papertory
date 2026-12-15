package org.marcesoft.backend.papertory.dto.informe;

import java.util.List;

/**
 * Contenido actual de una localización.
 */
public record InformeStockLocalizacionDTO(
        Long idLocalizacion,
        String nombre,
        String descripcion,
        long totalUnidades,
        List<StockProductoEnLocalizacionDTO> productos
) {
}
