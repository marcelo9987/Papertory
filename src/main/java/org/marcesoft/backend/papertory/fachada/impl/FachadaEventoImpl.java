package org.marcesoft.backend.papertory.fachada.impl;

import org.marcesoft.backend.papertory.dao.EventoDAO;
import org.marcesoft.backend.papertory.dto.evento.EventoDTO;
import org.marcesoft.backend.papertory.dto.evento.GuardarEventoDTO;
import org.marcesoft.backend.papertory.excepcion.ConflictoEstadoExcepcion;
import org.marcesoft.backend.papertory.excepcion.RecursoNoEncontradoExcepcion;
import org.marcesoft.backend.papertory.excepcion.ReglaNegocioExcepcion;
import org.marcesoft.backend.papertory.fachada.FachadaEvento;
import org.marcesoft.backend.papertory.modelo.Evento;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de {@link FachadaEvento}.
 */
@Service
@Validated
public class FachadaEventoImpl implements FachadaEvento {

    private final EventoDAO eventoDAO;

    public FachadaEventoImpl(EventoDAO eventoDAO) {
        this.eventoDAO = eventoDAO;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EventoDTO crear(GuardarEventoDTO dto) {
        Evento evento = new Evento(dto.nombre().trim(), dto.fecha());
        return aDTO(eventoDAO.guardar(evento));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public EventoDTO obtenerPorId(Long idEvento) {
        return aDTO(buscarEntidad(idEvento));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<EventoDTO> listarTodos() {
        return eventoDAO.listarTodos().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public List<EventoDTO> buscarPorRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ReglaNegocioExcepcion("El rango de fechas del evento no es válido");
        }
        return eventoDAO.buscarPorRangoFechas(desde, hasta).stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EventoDTO actualizar(Long idEvento, GuardarEventoDTO dto) {
        Evento evento = buscarEntidad(idEvento);
        evento.setNombre(dto.nombre().trim());
        evento.setFecha(dto.fecha());
        return aDTO(eventoDAO.guardar(evento));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Long idEvento) {
        Evento evento = buscarEntidad(idEvento);
        if (eventoDAO.tieneMovimientos(idEvento)) {
            throw new ConflictoEstadoExcepcion(
                    "No se puede eliminar el evento porque tiene movimientos asociados");
        }
        eventoDAO.eliminar(evento);
    }

    private Evento buscarEntidad(Long idEvento) {
        return eventoDAO.buscarPorId(idEvento)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion(
                        "Evento no encontrado con id: " + idEvento));
    }

    private EventoDTO aDTO(Evento e) {
        return new EventoDTO(e.getIdEvento(), e.getNombre(), e.getFecha());
    }
}
