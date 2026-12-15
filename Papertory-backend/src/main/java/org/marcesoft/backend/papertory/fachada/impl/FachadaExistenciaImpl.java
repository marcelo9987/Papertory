package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.ExistenciaDAO;
import org.marcesoft.backend.papertory.dao.LocalizacionDAO;
import org.marcesoft.backend.papertory.dao.ProductoDAO;
import org.marcesoft.backend.papertory.dao.ProveedorDAO;
import org.marcesoft.backend.papertory.dto.existencia.CrearExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.RegistrarAperturaDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaExistencia;
import org.marcesoft.backend.papertory.modelo.Existencia;
import org.marcesoft.backend.papertory.modelo.ExistenciaStock;
import org.marcesoft.backend.papertory.modelo.Localizacion;
import org.marcesoft.backend.papertory.modelo.Producto;
import org.marcesoft.backend.papertory.modelo.Proveedor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de {@link FachadaExistencia}.
 */
@Service
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
public class FachadaExistenciaImpl implements FachadaExistencia {

    private final ExistenciaDAO existenciaDAO;
    private final ProductoDAO productoDAO;
    private final LocalizacionDAO localizacionDAO;
    private final ProveedorDAO proveedorDAO;

    public FachadaExistenciaImpl(ExistenciaDAO existenciaDAO,
                                 ProductoDAO productoDAO,
                                 LocalizacionDAO localizacionDAO,
                                 ProveedorDAO proveedorDAO) {
        this.existenciaDAO = existenciaDAO;
        this.productoDAO = productoDAO;
        this.localizacionDAO = localizacionDAO;
        this.proveedorDAO = proveedorDAO;
    }

    @Override
    @Transactional
    public ExistenciaDTO registrarRecepcion(CrearExistenciaDTO dto) {
        Producto producto = productoDAO.buscarPorId(dto.idProducto())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Producto no encontrado con id: " + dto.idProducto()));

        if (!producto.estaActivo()) {
            throw new ConflictoEstadoExcepcion(
                    "No se pueden registrar nuevas existencias de un producto inactivo");
        }

        Localizacion localizacion = localizacionDAO.buscarPorId(dto.idLocalizacion())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Localización no encontrada con id: " + dto.idLocalizacion()));

        Proveedor proveedor = proveedorDAO.buscarPorId(dto.idProveedor())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Proveedor no encontrado con id: " + dto.idProveedor()));

        LocalDate hoy = LocalDate.now();
        LocalDate fechaEntrada = dto.fechaEntrada() != null ? dto.fechaEntrada() : hoy;
        if (fechaEntrada.isAfter(hoy)) {
            throw new ReglaNegocioExcepcion("La fecha de entrada no puede ser futura");
        }

        if (dto.fechaApertura() != null) {
            validarRangoFechaApertura(dto.fechaApertura(), fechaEntrada, hoy);
        }

        Existencia existencia = new Existencia(
                producto,
                localizacion,
                proveedor,
                fechaEntrada,
                dto.fechaApertura(),
                dto.cantidadInicial()
        );
        Existencia guardada = existenciaDAO.guardar(existencia);

        return new ExistenciaDTO(
                guardada.getIdExistencia(),
                producto.getIdProducto(),
                producto.getCodigo(),
                producto.getNombre(),
                localizacion.getIdLocalizacion(),
                localizacion.getNombre(),
                proveedor.getIdProveedor(),
                proveedor.getNombre(),
                guardada.getFechaEntrada(),
                guardada.getFechaApertura(),
                guardada.getCantidadInicial(),
                guardada.getCantidadInicial().longValue()
        );
    }

    @Override
    @Transactional
    public ExistenciaDTO registrarApertura(Long idExistencia, RegistrarAperturaDTO dto) {
        Existencia existencia = existenciaDAO.buscarPorIdConBloqueo(idExistencia)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Existencia no encontrada con id: " + idExistencia));

        if (existencia.getFechaApertura() != null) {
            throw new ConflictoEstadoExcepcion(
                    "La fecha de apertura ya está registrada y no puede modificarse");
        }

        validarRangoFechaApertura(dto.fechaApertura(), existencia.getFechaEntrada(), LocalDate.now());
        existencia.setFechaApertura(dto.fechaApertura());
        existenciaDAO.guardar(existencia);

        return obtenerPorId(idExistencia);
    }

    @Override
    @Transactional(readOnly = true)
    public ExistenciaDTO obtenerPorId(Long idExistencia) {
        ExistenciaStock stock = existenciaDAO.buscarStockPorId(idExistencia)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Existencia no encontrada con id: " + idExistencia));
        return aDTO(stock);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExistenciaDTO> listarTodas() {
        return existenciaDAO.listarConStock().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExistenciaDTO> listarPorProducto(Long idProducto) {
        return existenciaDAO.listarPorProductoConStock(idProducto).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExistenciaDTO> listarPorLocalizacion(Long idLocalizacion) {
        return existenciaDAO.listarPorLocalizacionConStock(idLocalizacion).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long obtenerStockTotalPorProducto(Long idProducto) {
        if (productoDAO.buscarPorId(idProducto).isEmpty()) {
            throw new RecursoNoEncontradoExcepcion("Producto no encontrado con id: " + idProducto);
        }
        return existenciaDAO.calcularStockTotalPorProducto(idProducto);
    }

    private void validarRangoFechaApertura(LocalDate fechaApertura, LocalDate fechaEntrada, LocalDate hoy) {
        if (fechaApertura.isBefore(fechaEntrada)) {
            throw new ReglaNegocioExcepcion(
                    "La fecha de apertura no puede ser anterior a la fecha de entrada (" + fechaEntrada + ")");
        }
        if (fechaApertura.isAfter(hoy)) {
            throw new ReglaNegocioExcepcion("La fecha de apertura no puede ser futura");
        }
    }

    private ExistenciaDTO aDTO(ExistenciaStock es) {
        return new ExistenciaDTO(
                es.getIdExistencia(),
                es.getProducto().getIdProducto(),
                es.getProducto().getCodigo(),
                es.getProducto().getNombre(),
                es.getLocalizacion().getIdLocalizacion(),
                es.getLocalizacion().getNombre(),
                es.getProveedor().getIdProveedor(),
                es.getProveedor().getNombre(),
                es.getFechaEntrada(),
                es.getFechaApertura(),
                es.getCantidadInicial(),
                es.getCantidadActual()
        );
    }
}
