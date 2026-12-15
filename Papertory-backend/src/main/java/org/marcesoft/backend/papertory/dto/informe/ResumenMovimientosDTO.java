package org.marcesoft.backend.papertory.dto.informe;

/**
 * Unidades movidas por tipo de movimiento.
 *
 * @param variacionNeta efecto sobre el stock: devoluciones + ajustes de entrada
 *                      − salidas − pérdidas − ajustes de salida
 */
public record ResumenMovimientosDTO(
        long salidas,
        long devoluciones,
        long perdidas,
        long ajustesEntrada,
        long ajustesSalida,
        long variacionNeta
) {
}
