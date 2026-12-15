package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Consultas agregadas de solo lectura para los informes de inventario.
 * La agregación se realiza en PostgreSQL; las fachadas solo reorganizan las filas.
 */
public interface InformeDAO {

    /**
     * Saldo de un producto en una localización (solo existencias con saldo positivo).
     *
     * @param existencias número de existencias (lotes) con saldo en esa localización
     */
    record FilaStock(Long idProducto,
                     Long idLocalizacion,
                     String nombreLocalizacion,
                     long cantidad,
                     long existencias) {
    }

    /**
     * Total de unidades movidas de un producto por tipo de movimiento.
     *
     * @param idEvento evento del movimiento; {@code null} en consultas no agrupadas por evento
     */
    record FilaMovimientos(Long idEvento,
                           Long idProducto,
                           String codigoProducto,
                           String nombreProducto,
                           TipoMovimiento tipo,
                           long cantidad) {
    }

    List<FilaStock> stockPorProductoYLocalizacion();

    /**
     * Totales por producto y tipo de los movimientos con fecha en {@code [desde, hasta]}.
     * Un límite nulo no restringe ese extremo.
     */
    List<FilaMovimientos> totalesMovimientosPorProducto(LocalDate desde, LocalDate hasta);

    /**
     * Totales por evento, producto y tipo de los movimientos asociados a los eventos indicados.
     */
    List<FilaMovimientos> totalesMovimientosPorEvento(Collection<Long> idsEvento);
}
