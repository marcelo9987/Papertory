package org.marcesoft.backend.papertory.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marcesoft.backend.papertory.dao.UsuarioDAO;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación JPA del DAO de {@link Usuario}.
 */
@Repository
public class UsuarioDAOImpl implements UsuarioDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Usuario guardar(Usuario usuario) {
        if (usuario.getIdUsuario() == null) {
            entityManager.persist(usuario);
            return usuario;
        }
        return entityManager.merge(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long idUsuario) {
        return Optional.ofNullable(entityManager.find(Usuario.class, idUsuario));
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return entityManager.createQuery(
                        "SELECT u FROM Usuario u WHERE u.correo = :correo", Usuario.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existePorCorreo(String correo) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo", Long.class)
                .setParameter("correo", correo)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public boolean existePorCorreoExcluyendoId(String correo, Long idUsuario) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo AND u.idUsuario <> :idUsuario",
                        Long.class)
                .setParameter("correo", correo)
                .setParameter("idUsuario", idUsuario)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public List<Usuario> listarTodos() {
        return entityManager.createQuery(
                        "SELECT u FROM Usuario u ORDER BY u.idUsuario", Usuario.class)
                .getResultList();
    }

    @Override
    public List<Usuario> listarActivos() {
        return entityManager.createQuery(
                        "SELECT u FROM Usuario u WHERE u.activo = true ORDER BY u.idUsuario", Usuario.class)
                .getResultList();
    }

    @Override
    public boolean tieneMovimientos(Long idUsuario) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(m) FROM Movimiento m WHERE m.usuario.idUsuario = :idUsuario", Long.class)
                .setParameter("idUsuario", idUsuario)
                .getSingleResult();
        return total > 0;
    }

    @Override
    public void eliminar(Usuario usuario) {
        Usuario gestionado = entityManager.contains(usuario) ? usuario : entityManager.merge(usuario);
        entityManager.remove(gestionado);
    }
}
