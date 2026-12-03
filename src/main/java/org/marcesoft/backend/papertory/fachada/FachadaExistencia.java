package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.existencia.CrearExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.ExistenciaDTO;
import org.marcesoft.backend.papertory.dto.existencia.RegistrarAperturaDTO;

import java.util.List;

/**
 * Fachada de gestión de existencias (remesas físicas y cálculo de stock).
 */
public interface FachadaExistencia {

    ExistenciaDTO registrarRecepcion(@Valid CrearExistenciaDTO dto);

    ExistenciaDTO registrarApertura(Long idExistencia, @Valid RegistrarAperturaDTO dto);

    ExistenciaDTO obtenerPorId(Long idExistencia);

    List<ExistenciaDTO> listarTodas();

    List<ExistenciaDTO> listarPorProducto(Long idProducto);

    List<ExistenciaDTO> listarPorLocalizacion(Long idLocalizacion);

    long obtenerStockTotalPorProducto(Long idProducto);
}
