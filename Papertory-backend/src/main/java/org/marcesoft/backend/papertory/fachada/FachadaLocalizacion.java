package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.localizacion.GuardarLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.localizacion.LocalizacionDTO;

import java.util.List;

/**
 * Fachada de gestión de localizaciones físicas de almacenamiento.
 */
public interface FachadaLocalizacion {

    LocalizacionDTO crear(@Valid GuardarLocalizacionDTO dto);

    LocalizacionDTO obtenerPorId(Long idLocalizacion);

    List<LocalizacionDTO> listarTodas();

    LocalizacionDTO actualizar(Long idLocalizacion, @Valid GuardarLocalizacionDTO dto);

    void eliminar(Long idLocalizacion);
}
