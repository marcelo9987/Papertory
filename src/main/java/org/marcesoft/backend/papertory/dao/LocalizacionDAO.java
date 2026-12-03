package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Localizacion;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Localizacion}.
 */
public interface LocalizacionDAO {

    Localizacion guardar(Localizacion localizacion);

    Optional<Localizacion> buscarPorId(Long idLocalizacion);

    List<Localizacion> listarTodas();

    boolean tieneExistencias(Long idLocalizacion);

    void eliminar(Localizacion localizacion);
}
