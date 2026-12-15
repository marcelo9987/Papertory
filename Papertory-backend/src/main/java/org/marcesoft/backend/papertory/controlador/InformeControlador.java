package org.marcesoft.backend.papertory.controlador;

import org.marcesoft.backend.papertory.dto.informe.InformeConsumoEventoDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeMovimientosDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.informe.InformeStockProductoDTO;
import org.marcesoft.backend.papertory.fachada.FachadaInforme;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Informes de solo lectura sobre el estado del inventario. Fechas en formato ISO ({@code AAAA-MM-DD}).
 */
@RestController
@RequestMapping("/api/informes")
public class InformeControlador {

    private final FachadaInforme fachadaInforme;

    public InformeControlador(FachadaInforme fachadaInforme) {
        this.fachadaInforme = fachadaInforme;
    }

    /**
     * Stock actual por producto con desglose por localización.
     */
    @GetMapping("/stock")
    public List<InformeStockProductoDTO> stock(@RequestParam(required = false) TipoProducto tipo,
                                               @RequestParam(defaultValue = "false") boolean soloActivos) {
        return fachadaInforme.stockPorProducto(tipo, soloActivos);
    }

    /**
     * Productos activos con stock total menor o igual que {@code umbral}: candidatos a reposición.
     */
    @GetMapping("/stock-bajo")
    public List<InformeStockProductoDTO> stockBajo(@RequestParam long umbral) {
        return fachadaInforme.productosBajoUmbral(umbral);
    }

    /**
     * Contenido actual de cada localización.
     */
    @GetMapping("/localizaciones")
    public List<InformeStockLocalizacionDTO> localizaciones() {
        return fachadaInforme.stockPorLocalizacion();
    }

    /**
     * Salidas, devoluciones, pérdidas y ajustes por producto en el período indicado (límites opcionales).
     */
    @GetMapping("/movimientos")
    public InformeMovimientosDTO movimientos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return fachadaInforme.resumenMovimientos(desde, hasta);
    }

    /**
     * Consumo de material por evento; con {@code ?desde=&hasta=} solo los eventos de ese rango.
     */
    @GetMapping("/eventos")
    public List<InformeConsumoEventoDTO> eventos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return fachadaInforme.consumoPorEventos(desde, hasta);
    }

    @GetMapping("/eventos/{id}")
    public InformeConsumoEventoDTO evento(@PathVariable Long id) {
        return fachadaInforme.consumoPorEvento(id);
    }
}
