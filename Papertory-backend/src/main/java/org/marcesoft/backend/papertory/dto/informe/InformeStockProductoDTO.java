package org.marcesoft.backend.papertory.dto.informe;

import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.util.List;

/**
 * Stock actual de un producto con su desglose por localización.
 *
 * @param existenciasConSaldo número de existencias (lotes) con saldo positivo
 * @param localizaciones      solo las localizaciones donde queda saldo
 */
public record InformeStockProductoDTO(
        Long idProducto,
        String codigo,
        String nombre,
        TipoProducto tipoProducto,
        boolean activo,
        long stockTotal,
        long existenciasConSaldo,
        List<StockEnLocalizacionDTO> localizaciones
) {
}
