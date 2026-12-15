package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.EventoDAO;
import org.marcesoft.backend.papertory.dao.InformeDAO;
import org.marcesoft.backend.papertory.dao.InformeDAO.FilaMovimientos;
import org.marcesoft.backend.papertory.dao.InformeDAO.FilaStock;
import org.marcesoft.backend.papertory.dao.LocalizacionDAO;
import org.marcesoft.backend.papertory.dao.ProductoDAO;
import org.marcesoft.backend.papertory.dto.informe.InformeConsumoEventoDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeMovimientosDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockProductoDTO;
import org.marcesoft.backend.papertory.dto.informe.MovimientosProductoDTO;
import org.marcesoft.backend.papertory.dto.informe.ResumenMovimientosDTO;
import org.marcesoft.backend.papertory.dto.informe.StockEnLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.informe.StockProductoEnLocalizacionDTO;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaInforme;
import org.marcesoft.backend.papertory.modelo.Evento;
import org.marcesoft.backend.papertory.modelo.Localizacion;
import org.marcesoft.backend.papertory.modelo.Producto;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación de {@link FachadaInforme}. Las sumas se calculan en PostgreSQL mediante
 * {@link InformeDAO}; aquí solo se combinan con el catálogo y se reorganizan para la respuesta.
 */
@Service
@PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
@Transactional(readOnly = true)
public class FachadaInformeImpl implements FachadaInforme {

    private final InformeDAO informeDAO;
    private final ProductoDAO productoDAO;
    private final LocalizacionDAO localizacionDAO;
    private final EventoDAO eventoDAO;

    public FachadaInformeImpl(InformeDAO informeDAO,
                              ProductoDAO productoDAO,
                              LocalizacionDAO localizacionDAO,
                              EventoDAO eventoDAO) {
        this.informeDAO = informeDAO;
        this.productoDAO = productoDAO;
        this.localizacionDAO = localizacionDAO;
        this.eventoDAO = eventoDAO;
    }

    // ------------------------------------------------------------------ Stock

    @Override
    public List<InformeStockProductoDTO> stockPorProducto(TipoProducto tipo, boolean soloActivos) {
        List<Producto> productos = tipo != null ? productoDAO.listarPorTipo(tipo) : productoDAO.listarTodos();
        return construirStockPorProducto(productos.stream()
                .filter(p -> !soloActivos || p.estaActivo())
                .toList());
    }

    @Override
    public List<InformeStockProductoDTO> productosBajoUmbral(long umbral) {
        if (umbral < 0) {
            throw new ReglaNegocioExcepcion("El umbral de stock no puede ser negativo");
        }
        return construirStockPorProducto(productoDAO.listarActivos()).stream()
                .filter(p -> p.stockTotal() <= umbral)
                .sorted(Comparator.comparingLong(InformeStockProductoDTO::stockTotal)
                        .thenComparing(InformeStockProductoDTO::codigo))
                .toList();
    }

    @Override
    public List<InformeStockLocalizacionDTO> stockPorLocalizacion() {
        Map<Long, Producto> productos = productoDAO.listarTodos().stream()
                .collect(Collectors.toMap(Producto::getIdProducto, p -> p));
        Map<Long, List<FilaStock>> filasPorLocalizacion = informeDAO.stockPorProductoYLocalizacion().stream()
                .collect(Collectors.groupingBy(FilaStock::idLocalizacion));

        return localizacionDAO.listarTodas().stream()
                .sorted(Comparator.comparing(Localizacion::getNombre))
                .map(l -> {
                    List<StockProductoEnLocalizacionDTO> lineas = filasPorLocalizacion
                            .getOrDefault(l.getIdLocalizacion(), List.of()).stream()
                            .map(f -> {
                                Producto p = productos.get(f.idProducto());
                                return new StockProductoEnLocalizacionDTO(
                                        p.getIdProducto(), p.getCodigo(), p.getNombre(),
                                        f.cantidad(), f.existencias());
                            })
                            .sorted(Comparator.comparing(StockProductoEnLocalizacionDTO::codigo))
                            .toList();
                    long total = lineas.stream().mapToLong(StockProductoEnLocalizacionDTO::cantidad).sum();
                    return new InformeStockLocalizacionDTO(
                            l.getIdLocalizacion(), l.getNombre(), l.getDescripcion(), total, lineas);
                })
                .toList();
    }

    private List<InformeStockProductoDTO> construirStockPorProducto(List<Producto> productos) {
        Map<Long, List<FilaStock>> filasPorProducto = informeDAO.stockPorProductoYLocalizacion().stream()
                .collect(Collectors.groupingBy(FilaStock::idProducto));

        return productos.stream()
                .sorted(Comparator.comparing(Producto::getCodigo))
                .map(p -> {
                    List<FilaStock> filas = filasPorProducto.getOrDefault(p.getIdProducto(), List.of());
                    List<StockEnLocalizacionDTO> localizaciones = filas.stream()
                            .map(f -> new StockEnLocalizacionDTO(
                                    f.idLocalizacion(), f.nombreLocalizacion(), f.cantidad(), f.existencias()))
                            .toList();
                    return new InformeStockProductoDTO(
                            p.getIdProducto(),
                            p.getCodigo(),
                            p.getNombre(),
                            p.getTipoProducto(),
                            p.estaActivo(),
                            filas.stream().mapToLong(FilaStock::cantidad).sum(),
                            filas.stream().mapToLong(FilaStock::existencias).sum(),
                            localizaciones);
                })
                .toList();
    }

    // ------------------------------------------------------------------ Movimientos

    @Override
    public InformeMovimientosDTO resumenMovimientos(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        List<FilaMovimientos> filas = informeDAO.totalesMovimientosPorProducto(desde, hasta);
        return new InformeMovimientosDTO(desde, hasta, Acumulador.de(filas).aDTO(), porProducto(filas));
    }

    @Override
    public List<InformeConsumoEventoDTO> consumoPorEventos(LocalDate desde, LocalDate hasta) {
        List<Evento> eventos;
        if (desde == null && hasta == null) {
            eventos = eventoDAO.listarTodos();
        } else if (desde == null || hasta == null) {
            throw new ReglaNegocioExcepcion("Para filtrar por fechas se deben indicar 'desde' y 'hasta'");
        } else {
            validarRango(desde, hasta);
            eventos = eventoDAO.buscarPorRangoFechas(desde, hasta);
        }
        return construirConsumo(eventos);
    }

    @Override
    public InformeConsumoEventoDTO consumoPorEvento(Long idEvento) {
        Evento evento = eventoDAO.buscarPorId(idEvento)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Evento no encontrado con id: " + idEvento));
        return construirConsumo(List.of(evento)).getFirst();
    }

    private List<InformeConsumoEventoDTO> construirConsumo(List<Evento> eventos) {
        Map<Long, List<FilaMovimientos>> filasPorEvento = informeDAO
                .totalesMovimientosPorEvento(eventos.stream().map(Evento::getIdEvento).toList()).stream()
                .collect(Collectors.groupingBy(FilaMovimientos::idEvento));

        return eventos.stream()
                .sorted(Comparator.comparing(Evento::getFecha).thenComparing(Evento::getIdEvento))
                .map(ev -> {
                    List<FilaMovimientos> filas = filasPorEvento.getOrDefault(ev.getIdEvento(), List.of());
                    ResumenMovimientosDTO totales = Acumulador.de(filas).aDTO();
                    return new InformeConsumoEventoDTO(
                            ev.getIdEvento(), ev.getNombre(), ev.getFecha(),
                            totales, -totales.variacionNeta(), porProducto(filas));
                })
                .toList();
    }

    private static List<MovimientosProductoDTO> porProducto(List<FilaMovimientos> filas) {
        Map<Long, List<FilaMovimientos>> agrupadas = filas.stream()
                .collect(Collectors.groupingBy(FilaMovimientos::idProducto, LinkedHashMap::new, Collectors.toList()));
        return agrupadas.values().stream()
                .map(grupo -> {
                    FilaMovimientos primera = grupo.getFirst();
                    ResumenMovimientosDTO resumen = Acumulador.de(grupo).aDTO();
                    return new MovimientosProductoDTO(primera.idProducto(), primera.codigoProducto(),
                            primera.nombreProducto(), resumen, -resumen.variacionNeta());
                })
                .sorted(Comparator.comparing(MovimientosProductoDTO::codigo))
                .toList();
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioExcepcion("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
    }

    /**
     * Suma cantidades por tipo de movimiento.
     */
    private static final class Acumulador {

        private final Map<TipoMovimiento, Long> totales = new LinkedHashMap<>();

        static Acumulador de(List<FilaMovimientos> filas) {
            Acumulador acumulador = new Acumulador();
            filas.forEach(f -> acumulador.totales.merge(f.tipo(), f.cantidad(), Long::sum));
            return acumulador;
        }

        ResumenMovimientosDTO aDTO() {
            long variacion = totales.entrySet().stream()
                    .mapToLong(e -> e.getKey().esIncremento() ? e.getValue() : -e.getValue())
                    .sum();
            return new ResumenMovimientosDTO(
                    total(TipoMovimiento.SALIDA),
                    total(TipoMovimiento.DEVOLUCION),
                    total(TipoMovimiento.PERDIDA),
                    total(TipoMovimiento.AJUSTE_ENTRADA),
                    total(TipoMovimiento.AJUSTE_SALIDA),
                    variacion);
        }

        private long total(TipoMovimiento tipo) {
            return totales.getOrDefault(tipo, 0L);
        }
    }
}
