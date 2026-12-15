package org.marcesoft.backend.papertory.dto.informe;

import java.time.LocalDate;
import java.util.List;

/**
 * Material consumido en un evento: salidas menos lo devuelto, con pérdidas y ajustes.
 */
public record InformeConsumoEventoDTO(
        Long idEvento,
        String nombre,
        LocalDate fecha,
        ResumenMovimientosDTO totales,
        long consumoNeto,
        List<MovimientosProductoDTO> productos
) {
}
