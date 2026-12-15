package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.EventoDAO;
import org.marcesoft.backend.papertory.modelo.Evento;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Evento}.
 */
@Repository
public class EventoDAOImpl implements EventoDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Evento guardar(Evento evento) {
        if (evento.getIdEvento() == null) {
            entityManager.persist(evento);
            return evento;
        }
        return entityManager.merge(evento);
    }

    @Override
    public Optional<Evento> buscarPorId(Long idEvento) {
        return Optional.ofNullable(entityManager.find(Evento.class, idEvento));
    }

    @Override
    public List<Evento> listarTodos() {
        return entityManager.createQuery(
                        "SELECT ev FROM Evento ev ORDER BY ev.fecha DESC, ev.idEvento DESC", Evento.class)
                .getResultList();
    }

    @Override
    public List<Evento> buscarPorRangoFechas(LocalDate desde, LocalDate hasta) {
        return entityManager.createQuery(
                        "SELECT ev FROM Evento ev WHERE ev.fecha BETWEEN :desde AND :hasta ORDER BY ev.fecha ASC",
                        Evento.class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getResultList();
    }

    @Override
    public boolean tieneMovimientos(Long idEvento) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(m) FROM Movimiento m WHERE m.evento.idEvento = :idEvento", Long.class)
                .setParameter("idEvento", idEvento)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public void eliminar(Evento evento) {
        Evento gestionado = entityManager.contains(evento) ? evento : entityManager.merge(evento);
        entityManager.remove(gestionado);
    }
}
