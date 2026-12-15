package org.marcesoft.backend.papertory.fachada;

import org.marcesoft.backend.papertory.dto.informe.InformeConsumoEventoDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeMovimientosDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockProductoDTO;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.time.LocalDate;
import java.util.List;

/**
 * Fachada de informes de solo lectura sobre el estado del inventario.
 */
public interface FachadaInforme {

    /**
     * Stock actual de cada producto (incluidos los que no tienen saldo), con desglose por localización.
     *
     * @param tipo        filtra por tipo de producto; {@code null} para todos
     * @param soloActivos excluye los productos desactivados
     */
    List<InformeStockProductoDTO> stockPorProducto(TipoProducto tipo, boolean soloActivos);

    /**
     * Productos activos cuyo stock total es menor o igual que {@code umbral}, de menor a mayor stock.
     */
    List<InformeStockProductoDTO> productosBajoUmbral(long umbral);

    /**
     * Contenido actual de cada localización.
     */
    List<InformeStockLocalizacionDTO> stockPorLocalizacion();

    /**
     * Movimientos agregados por producto con fecha en {@code [desde, hasta]}; los nulos no limitan.
     */
    InformeMovimientosDTO resumenMovimientos(LocalDate desde, LocalDate hasta);

    /**
     * Consumo de material de los eventos con fecha en {@code [desde, hasta]}; ambos nulos: todos.
     */
    List<InformeConsumoEventoDTO> consumoPorEventos(LocalDate desde, LocalDate hasta);

    InformeConsumoEventoDTO consumoPorEvento(Long idEvento);
}
