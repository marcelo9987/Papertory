package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.ProductoDAO;
import org.marcesoft.backend.papertory.modelo.Producto;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Producto} y sus subclases.
 */
@Repository
public class ProductoDAOImpl implements ProductoDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public <T extends Producto> T guardar(T producto) {
        if (producto.getIdProducto() == null) {
            entityManager.persist(producto);
            return producto;
        }
        return entityManager.merge(producto);
    }

    @Override
    public Optional<Producto> buscarPorId(Long idProducto) {
        return Optional.ofNullable(entityManager.find(Producto.class, idProducto));
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        return entityManager.createQuery(
                        "SELECT p FROM Producto p WHERE p.codigo = :codigo", Producto.class)
                .setParameter("codigo", codigo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Producto p WHERE p.codigo = :codigo", Long.class)
                .setParameter("codigo", codigo)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public boolean existePorCodigoExcluyendoId(String codigo, Long idProducto) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(p) FROM Producto p WHERE p.codigo = :codigo AND p.idProducto <> :idProducto",
                        Long.class)
                .setParameter("codigo", codigo)
                .setParameter("idProducto", idProducto)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public List<Producto> listarTodos() {
        return entityManager.createQuery(
                        "SELECT p FROM Producto p ORDER BY p.idProducto", Producto.class)
                .getResultList();
    }

    @Override
    public List<Producto> listarActivos() {
        return entityManager.createQuery(
                        "SELECT p FROM Producto p WHERE p.activo = true ORDER BY p.idProducto", Producto.class)
                .getResultList();
    }

    @Override
    public List<Producto> listarPorTipo(TipoProducto tipoProducto) {
        return entityManager.createQuery(
                        "SELECT p FROM Producto p WHERE p.tipoProducto = :tipoProducto ORDER BY p.idProducto",
                        Producto.class)
                .setParameter("tipoProducto", tipoProducto)
                .getResultList();
    }

    @Override
    public boolean tieneExistencias(Long idProducto) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(e) FROM Existencia e WHERE e.producto.idProducto = :idProducto", Long.class)
                .setParameter("idProducto", idProducto)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public void eliminar(Producto producto) {
        Producto gestionado = entityManager.contains(producto) ? producto : entityManager.merge(producto);
        entityManager.remove(gestionado);
    }
}
