package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.ProveedorDAO;
import org.marcesoft.backend.papertory.modelo.Proveedor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Proveedor}.
 */
@Repository
public class ProveedorDAOImpl implements ProveedorDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Proveedor guardar(Proveedor proveedor) {
        if (proveedor.getIdProveedor() == null) {
            entityManager.persist(proveedor);
            return proveedor;
        }
        return entityManager.merge(proveedor);
    }

    @Override
    public Optional<Proveedor> buscarPorId(Long idProveedor) {
        return Optional.ofNullable(entityManager.find(Proveedor.class, idProveedor));
    }

    @Override
    public Optional<Proveedor> buscarPorVatid(String vatid) {
        return entityManager.createQuery(
                        "SELECT p FROM Proveedor p WHERE p.vatid = :vatid", Proveedor.class)
                .setParameter("vatid", vatid)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existePorVatid(String vatid) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Proveedor p WHERE p.vatid = :vatid", Long.class)
                .setParameter("vatid", vatid)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public boolean existePorVatidExcluyendoId(String vatid, Long idProveedor) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Proveedor p WHERE p.vatid = :vatid AND p.idProveedor <> :idProveedor",
                        Long.class)
                .setParameter("vatid", vatid)
                .setParameter("idProveedor", idProveedor)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public List<Proveedor> listarTodos() {
        return entityManager.createQuery(
                        "SELECT p FROM Proveedor p ORDER BY p.idProveedor", Proveedor.class)
                .getResultList();
    }

    @Override
    public boolean tieneExistencias(Long idProveedor) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(e) FROM Existencia e WHERE e.proveedor.idProveedor = :idProveedor", Long.class)
                .setParameter("idProveedor", idProveedor)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public void eliminar(Proveedor proveedor) {
        Proveedor gestionado = entityManager.contains(proveedor) ? proveedor : entityManager.merge(proveedor);
        entityManager.remove(gestionado);
    }
}
