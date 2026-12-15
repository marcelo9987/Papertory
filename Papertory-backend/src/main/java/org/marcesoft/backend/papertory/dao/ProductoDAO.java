package org.marcesoft.backend.papertory.dao;

import org.marcesoft.backend.papertory.modelo.Producto;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la jerarquía {@link Producto}.
 */
public interface ProductoDAO {

    <T extends Producto> T guardar(T producto);

    Optional<Producto> buscarPorId(Long idProducto);

    Optional<Producto> buscarPorCodigo(String codigo);

    boolean existePorCodigo(String codigo);

    boolean existePorCodigoExcluyendoId(String codigo, Long idProducto);

    List<Producto> listarTodos();

    List<Producto> listarActivos();

    List<Producto> listarPorTipo(TipoProducto tipoProducto);

    boolean tieneExistencias(Long idProducto);

    void eliminar(Producto producto);
}
