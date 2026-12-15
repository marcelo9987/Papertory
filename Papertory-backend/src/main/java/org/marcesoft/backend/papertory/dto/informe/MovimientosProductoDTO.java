package org.marcesoft.backend.papertory.dto.informe;

/**
 * Movimientos agregados de un producto.
 *
 * @param consumoNeto unidades que han salido del stock y no han vuelto (−variacionNeta)
 */
public record MovimientosProductoDTO(
        Long idProducto,
        String codigo,
        String nombre,
        ResumenMovimientosDTO movimientos,
        long consumoNeto
) {
}
