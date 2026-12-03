package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Proveedor;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Proveedor}.
 */
public interface ProveedorDAO {

    Proveedor guardar(Proveedor proveedor);

    Optional<Proveedor> buscarPorId(Long idProveedor);

    Optional<Proveedor> buscarPorVatid(String vatid);

    boolean existePorVatid(String vatid);

    boolean existePorVatidExcluyendoId(String vatid, Long idProveedor);

    List<Proveedor> listarTodos();

    boolean tieneExistencias(Long idProveedor);

    void eliminar(Proveedor proveedor);
}
