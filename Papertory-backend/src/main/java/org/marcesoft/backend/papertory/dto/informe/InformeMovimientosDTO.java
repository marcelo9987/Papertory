package org.marcesoft.backend.papertory.dto.informe;

import java.time.LocalDate;
import java.util.List;

/**
 * Movimientos de un período, totales y por producto. {@code desde}/{@code hasta} nulos: sin límite.
 */
public record InformeMovimientosDTO(
        LocalDate desde,
        LocalDate hasta,
        ResumenMovimientosDTO totales,
        List<MovimientosProductoDTO> productos
) {
}
