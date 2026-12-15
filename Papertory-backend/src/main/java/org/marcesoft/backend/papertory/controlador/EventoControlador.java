package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.evento.EventoDTO;
import org.marcesoft.backend.papertory.dto.evento.GuardarEventoDTO;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaEvento;
import org.marcesoft.backend.papertory.fachada.FachadaMovimiento;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Gestión de eventos a los que se asocian los movimientos de material.
 */
@RestController
@RequestMapping(EventoControlador.RUTA)
public class EventoControlador {

    static final String RUTA = "/api/eventos";

    private final FachadaEvento fachadaEvento;
    private final FachadaMovimiento fachadaMovimiento;

    public EventoControlador(FachadaEvento fachadaEvento, FachadaMovimiento fachadaMovimiento) {
        this.fachadaEvento = fachadaEvento;
        this.fachadaMovimiento = fachadaMovimiento;
    }

    /**
     * Lista todos los eventos o, con {@code ?desde=AAAA-MM-DD&hasta=AAAA-MM-DD}, los de ese rango.
     */
    @GetMapping
    public List<EventoDTO> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (desde == null && hasta == null) {
            return fachadaEvento.listarTodos();
        }
        if (desde == null || hasta == null) {
            throw new ReglaNegocioExcepcion("Para filtrar por fechas se deben indicar 'desde' y 'hasta'");
        }
        return fachadaEvento.buscarPorRangoFechas(desde, hasta);
    }

    @GetMapping("/{id}")
    public EventoDTO obtener(@PathVariable Long id) {
        return fachadaEvento.obtenerPorId(id);
    }

    /**
     * Movimientos (salidas, devoluciones, pérdidas y ajustes) asociados al evento.
     */
    @GetMapping("/{id}/movimientos")
    public List<MovimientoDTO> movimientos(@PathVariable Long id) {
        fachadaEvento.obtenerPorId(id);
        return fachadaMovimiento.listarPorEvento(id);
    }

    @PostMapping
    public ResponseEntity<EventoDTO> crear(@Valid @RequestBody GuardarEventoDTO dto) {
        EventoDTO creado = fachadaEvento.crear(dto);
        return Respuestas.creado(RUTA, creado.idEvento(), creado);
    }

    @PutMapping("/{id}")
    public EventoDTO actualizar(@PathVariable Long id, @Valid @RequestBody GuardarEventoDTO dto) {
        return fachadaEvento.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fachadaEvento.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
