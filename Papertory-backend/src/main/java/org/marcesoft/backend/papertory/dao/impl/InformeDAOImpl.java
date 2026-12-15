package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.marcesoft.backend.papertory.dao.InformeDAO;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Implementación JPA de {@link InformeDAO} con consultas JPQL agregadas.
 */
@Repository
public class InformeDAOImpl implements InformeDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<FilaStock> stockPorProductoYLocalizacion() {
        entityManager.flush();
        return entityManager.createQuery(
                        """
                        SELECT p.idProducto, l.idLocalizacion, l.nombre, SUM(es.cantidadActual), COUNT(es)
                        FROM ExistenciaStock es
                        JOIN es.producto p
                        JOIN es.localizacion l
                        WHERE es.cantidadActual > 0
                        GROUP BY p.idProducto, l.idLocalizacion, l.nombre
                        ORDER BY p.idProducto, l.nombre
                        """,
                        Object[].class)
                .getResultStream()
                .map(f -> new FilaStock(
                        (Long) f[0],
                        (Long) f[1],
                        (String) f[2],
                        ((Number) f[3]).longValue(),
                        ((Number) f[4]).longValue()))
                .toList();
    }

    @Override
    public List<FilaMovimientos> totalesMovimientosPorProducto(LocalDate desde, LocalDate hasta) {
        entityManager.flush();
        StringBuilder jpql = new StringBuilder(
                """
                SELECT p.idProducto, p.codigo, p.nombre, m.tipo, SUM(m.cantidad)
                FROM Movimiento m
                JOIN m.existencia e
                JOIN e.producto p
                WHERE 1 = 1
                """);
        if (desde != null) {
            jpql.append(" AND m.fecha >= :desde");
        }
        if (hasta != null) {
            jpql.append(" AND m.fecha <= :hasta");
        }
        jpql.append(" GROUP BY p.idProducto, p.codigo, p.nombre, m.tipo ORDER BY p.codigo");

        TypedQuery<Object[]> consulta = entityManager.createQuery(jpql.toString(), Object[].class);
        if (desde != null) {
            consulta.setParameter("desde", desde);
        }
        if (hasta != null) {
            consulta.setParameter("hasta", hasta);
        }
        return consulta.getResultStream()
                .map(f -> new FilaMovimientos(
                        null,
                        (Long) f[0],
                        (String) f[1],
                        (String) f[2],
                        (TipoMovimiento) f[3],
                        ((Number) f[4]).longValue()))
                .toList();
    }

    @Override
    public List<FilaMovimientos> totalesMovimientosPorEvento(Collection<Long> idsEvento) {
        if (idsEvento.isEmpty()) {
            return List.of();
        }
        entityManager.flush();
        return entityManager.createQuery(
                        """
                        SELECT ev.idEvento, p.idProducto, p.codigo, p.nombre, m.tipo, SUM(m.cantidad)
                        FROM Movimiento m
                        JOIN m.evento ev
                        JOIN m.existencia e
                        JOIN e.producto p
                        WHERE ev.idEvento IN :idsEvento
                        GROUP BY ev.idEvento, p.idProducto, p.codigo, p.nombre, m.tipo
                        ORDER BY ev.idEvento, p.codigo
                        """,
                        Object[].class)
                .setParameter("idsEvento", idsEvento)
                .getResultStream()
                .map(f -> new FilaMovimientos(
                        (Long) f[0],
                        (Long) f[1],
                        (String) f[2],
                        (String) f[3],
                        (TipoMovimiento) f[4],
                        ((Number) f[5]).longValue()))
                .toList();
    }
}
