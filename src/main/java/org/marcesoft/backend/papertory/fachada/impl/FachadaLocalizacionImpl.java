package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.LocalizacionDAO;
import org.marcesoft.backend.papertory.dto.localizacion.GuardarLocalizacionDTO;
import org.marcesoft.backend.papertory.dto.localizacion.LocalizacionDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaLocalizacion;
import org.marcesoft.backend.papertory.modelo.Localizacion;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Implementación de {@link FachadaLocalizacion}.
 */
@Service
@Validated
public class FachadaLocalizacionImpl implements FachadaLocalizacion {

    private final LocalizacionDAO localizacionDAO;

    public FachadaLocalizacionImpl(LocalizacionDAO localizacionDAO) {
        this.localizacionDAO = localizacionDAO;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LocalizacionDTO crear(GuardarLocalizacionDTO dto) {
        Localizacion localizacion = new Localizacion(dto.nombre().trim(), dto.descripcion().trim());
        return aDTO(localizacionDAO.guardar(localizacion));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public LocalizacionDTO obtenerPorId(Long idLocalizacion) {
        return aDTO(buscarEntidad(idLocalizacion));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<LocalizacionDTO> listarTodas() {
        return localizacionDAO.listarTodas().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LocalizacionDTO actualizar(Long idLocalizacion, GuardarLocalizacionDTO dto) {
        Localizacion localizacion = buscarEntidad(idLocalizacion);
        localizacion.setNombre(dto.nombre().trim());
        localizacion.setDescripcion(dto.descripcion().trim());
        return aDTO(localizacionDAO.guardar(localizacion));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Long idLocalizacion) {
        Localizacion localizacion = buscarEntidad(idLocalizacion);
        if (localizacionDAO.tieneExistencias(idLocalizacion)) {
            throw new ConflictoEstadoExcepcion(
                    "No se puede eliminar la localización porque tiene existencias asociadas");
        }
        localizacionDAO.eliminar(localizacion);
    }

    private Localizacion buscarEntidad(Long idLocalizacion) {
        return localizacionDAO.buscarPorId(idLocalizacion)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Localización no encontrada con id: " + idLocalizacion));
    }

    private LocalizacionDTO aDTO(Localizacion l) {
        return new LocalizacionDTO(l.getIdLocalizacion(), l.getNombre(), l.getDescripcion());
    }
}
