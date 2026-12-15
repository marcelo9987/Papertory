package org.marcesoft.backend.papertory.controlador;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.existencia.CrearExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.RegistrarAperturaDTO;
import org.marcesoft.backend.papertory.dto.movimiento.MovimientoDTO;
import org.marcesoft.backend.papertory.fachada.FachadaExistencia;
import org.marcesoft.backend.papertory.fachada.FachadaMovimiento;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Existencias: remesas recibidas de un producto, con su saldo calculado a partir de los movimientos.
 * <p>
 * No hay {@code PUT} ni {@code DELETE}: producto, proveedor, localización, fecha de entrada y cantidad
 * inicial son inmutables, y las existencias se conservan como historial.
 */
@RestController
@RequestMapping(ExistenciaControlador.RUTA)
public class ExistenciaControlador {

    static final String RUTA = "/api/existencias";

    private final FachadaExistencia fachadaExistencia;
    private final FachadaMovimiento fachadaMovimiento;

    public ExistenciaControlador(FachadaExistencia fachadaExistencia, FachadaMovimiento fachadaMovimiento) {
        this.fachadaExistencia = fachadaExistencia;
        this.fachadaMovimiento = fachadaMovimiento;
    }

    /**
     * Filtros opcionales (excluyentes): {@code ?idProducto=} o {@code ?idLocalizacion=}.
     */
    @GetMapping
    public List<ExistenciaDTO> listar(@RequestParam(required = false) Long idProducto,
                                      @RequestParam(required = false) Long idLocalizacion) {
        Respuestas.comoMaximoUnFiltro(idProducto, idLocalizacion);
        if (idProducto != null) {
            return fachadaExistencia.listarPorProducto(idProducto);
        }
        if (idLocalizacion != null) {
            return fachadaExistencia.listarPorLocalizacion(idLocalizacion);
        }
        return fachadaExistencia.listarTodas();
    }

    @GetMapping("/{id}")
    public ExistenciaDTO obtener(@PathVariable Long id) {
        return fachadaExistencia.obtenerPorId(id);
    }

    /**
     * Historial de movimientos de la existencia.
     */
    @GetMapping("/{id}/movimientos")
    public List<MovimientoDTO> movimientos(@PathVariable Long id) {
        fachadaExistencia.obtenerPorId(id);
        return fachadaMovimiento.listarPorExistencia(id);
    }

    /**
     * Registra la recepción de una remesa. La cantidad inicial no genera un movimiento.
     */
    @PostMapping
    public ResponseEntity<ExistenciaDTO> registrarRecepcion(@Valid @RequestBody CrearExistenciaDTO dto) {
        ExistenciaDTO creada = fachadaExistencia.registrarRecepcion(dto);
        return Respuestas.creado(RUTA, creada.idExistencia(), creada);
    }

    /**
     * Registra la fecha de apertura. Solo puede fijarse una vez.
     */
    @PatchMapping("/{id}/apertura")
    public ExistenciaDTO registrarApertura(@PathVariable Long id, @Valid @RequestBody RegistrarAperturaDTO dto) {
        return fachadaExistencia.registrarApertura(id, dto);
    }
}
