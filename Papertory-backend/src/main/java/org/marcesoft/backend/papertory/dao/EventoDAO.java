package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Evento;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Evento}.
 */
public interface EventoDAO {

    Evento guardar(Evento evento);

    Optional<Evento> buscarPorId(Long idEvento);

    List<Evento> listarTodos();

    List<Evento> buscarPorRangoFechas(LocalDate desde, LocalDate hasta);

    boolean tieneMovimientos(Long idEvento);

    void eliminar(Evento evento);
}
