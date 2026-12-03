package org.marcesoft.backend.papertory.dto.producto;

import org.marcesoft.backend.papertory.modelo.enums.ColorMerchandising;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.math.BigDecimal;

/**
 * Representación unificada de un producto del catálogo (material promocional o merchandising).
 */
public record ProductoDTO(
        Long idProducto,
        String nombre,
        String descripcion,
        String codigo,
        boolean activo,
        TipoProducto tipoProducto,
        String tipoMaterial,
        BigDecimal ancho,
        BigDecimal alto,
        String talla,
        ColorMerchandising color,
        BigDecimal precio,
        BigDecimal iva
) {
}
