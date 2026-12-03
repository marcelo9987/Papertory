package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.ExistenciaDAO;
import org.marcesoft.backend.papertory.modelo.Existencia;
import org.marcesoft.backend.papertory.modelo.ExistenciaStock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Existencia} y su vista {@link ExistenciaStock}.
 */
@Repository
public class ExistenciaDAOImpl implements ExistenciaDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Existencia guardar(Existencia existencia) {
        Existencia resultado;
        if (existencia.getIdExistencia() == null) {
            entityManager.persist(existencia);
            resultado = existencia;
        } else {
            resultado = entityManager.merge(existencia);
        }
        entityManager.flush();
        return resultado;
    }

    @Override
    public Optional<Existencia> buscarPorId(Long idExistencia) {
        return Optional.ofNullable(entityManager.find(Existencia.class, idExistencia));
    }

    @Override
    public Optional<Existencia> buscarPorIdConBloqueo(Long idExistencia) {
        return Optional.ofNullable(
                entityManager.find(Existencia.class, idExistencia, LockModeType.PESSIMISTIC_WRITE));
    }

    @Override
    public Optional<ExistenciaStock> buscarStockPorId(Long idExistencia) {
        entityManager.flush();
        Optional<ExistenciaStock> resultado = entityManager.createQuery(
                        """
                        SELECT es FROM ExistenciaStock es
                        JOIN FETCH es.producto
                        JOIN FETCH es.localizacion
                        JOIN FETCH es.proveedor
                        WHERE es.idExistencia = :idExistencia
                        """,
                        ExistenciaStock.class)
                .setParameter("idExistencia", idExistencia)
                .getResultStream()
                .findFirst();
        resultado.ifPresent(es -> {
            entityManager.refresh(es);
            entityManager.detach(es);
        });
        return resultado;
    }

    @Override
    public List<ExistenciaStock> listarConStock() {
        entityManager.flush();
        List<ExistenciaStock> lista = entityManager.createQuery(
                        """
                        SELECT es FROM ExistenciaStock es
                        JOIN FETCH es.producto
                        JOIN FETCH es.localizacion
                        JOIN FETCH es.proveedor
                        ORDER BY es.idExistencia
                        """,
                        ExistenciaStock.class)
                .getResultList();
        lista.forEach(entityManager::detach);
        return lista;
    }

    @Override
    public List<ExistenciaStock> listarPorProductoConStock(Long idProducto) {
        entityManager.flush();
        List<ExistenciaStock> lista = entityManager.createQuery(
                        """
                        SELECT es FROM ExistenciaStock es
                        JOIN FETCH es.producto p
                        JOIN FETCH es.localizacion
                        JOIN FETCH es.proveedor
                        WHERE p.idProducto = :idProducto
                        ORDER BY es.fechaEntrada ASC, es.idExistencia ASC
                        """,
                        ExistenciaStock.class)
                .setParameter("idProducto", idProducto)
                .getResultList();
        lista.forEach(entityManager::detach);
        return lista;
    }

    @Override
    public List<ExistenciaStock> listarPorLocalizacionConStock(Long idLocalizacion) {
        entityManager.flush();
        List<ExistenciaStock> lista = entityManager.createQuery(
                        """
                        SELECT es FROM ExistenciaStock es
                        JOIN FETCH es.producto
                        JOIN FETCH es.localizacion l
                        JOIN FETCH es.proveedor
                        WHERE l.idLocalizacion = :idLocalizacion
                        ORDER BY es.idExistencia
                        """,
                        ExistenciaStock.class)
                .setParameter("idLocalizacion", idLocalizacion)
                .getResultList();
        lista.forEach(entityManager::detach);
        return lista;
    }

    @Override
    public long calcularStockTotalPorProducto(Long idProducto) {
        entityManager.flush();
        Long total = entityManager.createQuery(
                        "SELECT COALESCE(SUM(es.cantidadActual), 0L) FROM ExistenciaStock es WHERE es.producto.idProducto = :idProducto",
                        Long.class)
                .setParameter("idProducto", idProducto)
                .getSingleResult();
        return total != null ? total : 0L;
    }
}
