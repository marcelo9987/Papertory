package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.LocalizacionDAO;
import org.marcesoft.backend.papertory.modelo.Localizacion;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Localizacion}.
 */
@Repository
public class LocalizacionDAOImpl implements LocalizacionDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Localizacion guardar(Localizacion localizacion) {
        if (localizacion.getIdLocalizacion() == null) {
            entityManager.persist(localizacion);
            return localizacion;
        }
        return entityManager.merge(localizacion);
    }

    @Override
    public Optional<Localizacion> buscarPorId(Long idLocalizacion) {
        return Optional.ofNullable(entityManager.find(Localizacion.class, idLocalizacion));
    }

    @Override
    public List<Localizacion> listarTodas() {
        return entityManager.createQuery(
                        "SELECT l FROM Localizacion l ORDER BY l.idLocalizacion", Localizacion.class)
                .getResultList();
    }

    @Override
    public boolean tieneExistencias(Long idLocalizacion) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(e) FROM Existencia e WHERE e.localizacion.idLocalizacion = :idLocalizacion",
                        Long.class)
                .setParameter("idLocalizacion", idLocalizacion)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public void eliminar(Localizacion localizacion) {
        Localizacion gestionado = entityManager.contains(localizacion)
                ? localizacion
                : entityManager.merge(localizacion);
        entityManager.remove(gestionado);
    }
}
