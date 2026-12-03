package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.MovimientoDAO;
import org.marcesoft.backend.papertory.modelo.Movimiento;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO inmutable de {@link Movimiento}.
 */
@Repository
public class MovimientoDAOImpl implements MovimientoDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Movimiento insertar(Movimiento movimiento) {
        entityManager.persist(movimiento);
        entityManager.flush();
        return movimiento;
    }

    @Override
    public Optional<Movimiento> buscarPorId(Long idMovimiento) {
        return entityManager.createQuery(
                        """
                        SELECT m FROM Movimiento m
                        JOIN FETCH m.existencia e
                        JOIN FETCH e.producto
                        JOIN FETCH m.usuario
                        LEFT JOIN FETCH m.evento
                        WHERE m.idMovimiento = :idMovimiento
                        """,
                        Movimiento.class)
                .setParameter("idMovimiento", idMovimiento)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Movimiento> listarPorExistencia(Long idExistencia) {
        return entityManager.createQuery(
                        """
                        SELECT m FROM Movimiento m
                        JOIN FETCH m.existencia e
                        JOIN FETCH e.producto
                        JOIN FETCH m.usuario
                        LEFT JOIN FETCH m.evento
                        WHERE e.idExistencia = :idExistencia
                        ORDER BY m.fecha ASC, m.idMovimiento ASC
                        """,
                        Movimiento.class)
                .setParameter("idExistencia", idExistencia)
                .getResultList();
    }

    @Override
    public List<Movimiento> listarPorEvento(Long idEvento) {
        return entityManager.createQuery(
                        """
                        SELECT m FROM Movimiento m
                        JOIN FETCH m.existencia e
                        JOIN FETCH e.producto
                        JOIN FETCH m.usuario
                        JOIN FETCH m.evento ev
                        WHERE ev.idEvento = :idEvento
                        ORDER BY m.fecha ASC, m.idMovimiento ASC
                        """,
                        Movimiento.class)
                .setParameter("idEvento", idEvento)
                .getResultList();
    }

    @Override
    public List<Movimiento> listarPorUsuario(Long idUsuario) {
        return entityManager.createQuery(
                        """
                        SELECT m FROM Movimiento m
                        JOIN FETCH m.existencia e
                        JOIN FETCH e.producto
                        JOIN FETCH m.usuario u
                        LEFT JOIN FETCH m.evento
                        WHERE u.idUsuario = :idUsuario
                        ORDER BY m.fecha DESC, m.idMovimiento DESC
                        """,
                        Movimiento.class)
                .setParameter("idUsuario", idUsuario)
                .getResultList();
    }

    @Override
    public List<Movimiento> listarTodos() {
        return entityManager.createQuery(
                        """
                        SELECT m FROM Movimiento m
                        JOIN FETCH m.existencia e
                        JOIN FETCH e.producto
                        JOIN FETCH m.usuario
                        LEFT JOIN FETCH m.evento
                        ORDER BY m.fecha DESC, m.idMovimiento DESC
                        """,
                        Movimiento.class)
                .getResultList();
    }
}
