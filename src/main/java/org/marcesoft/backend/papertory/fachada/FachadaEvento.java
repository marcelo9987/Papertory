package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.evento.EventoDTO;
import org.marcesoft.backend.papertory.dto.evento.GuardarEventoDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Fachada de gestión de eventos.
 */
public interface FachadaEvento {

    EventoDTO crear(@Valid GuardarEventoDTO dto);

    EventoDTO obtenerPorId(Long idEvento);

    List<EventoDTO> listarTodos();

    List<EventoDTO> buscarPorRangoFechas(LocalDate desde, LocalDate hasta);

    EventoDTO actualizar(Long idEvento, @Valid GuardarEventoDTO dto);

    void eliminar(Long idEvento);
}
