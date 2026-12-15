package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Movimiento;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad inmutable {@link Movimiento}.
 * <p>
 * Por diseño del registro inmutable, solo admite inserción y consultas; no expone
 * operaciones de actualización ni borrado.
 */
public interface MovimientoDAO {

    Movimiento insertar(Movimiento movimiento);

    Optional<Movimiento> buscarPorId(Long idMovimiento);

    List<Movimiento> listarPorExistencia(Long idExistencia);

    List<Movimiento> listarPorEvento(Long idEvento);

    List<Movimiento> listarPorUsuario(Long idUsuario);

    List<Movimiento> listarTodos();
}
