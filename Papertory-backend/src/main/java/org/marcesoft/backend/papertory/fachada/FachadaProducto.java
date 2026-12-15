package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.producto.GuardarMaterialPromocionalDTO;
import org.marcesoft.backend.papertory.dto.producto.GuardarMerchandisingDTO;
import org.marcesoft.backend.papertory.dto.producto.ProductoDTO;
import org.marcesoft.backend.papertory.modelo.enums.TipoProducto;

import java.util.List;

/**
 * Fachada de gestión del catálogo de productos (material promocional y merchandising).
 */
public interface FachadaProducto {

    ProductoDTO crearMaterialPromocional(@Valid GuardarMaterialPromocionalDTO dto);

    ProductoDTO crearMerchandising(@Valid GuardarMerchandisingDTO dto);

    ProductoDTO actualizarMaterialPromocional(Long idProducto, @Valid GuardarMaterialPromocionalDTO dto);

    ProductoDTO actualizarMerchandising(Long idProducto, @Valid GuardarMerchandisingDTO dto);

    ProductoDTO cambiarEstadoActivo(Long idProducto, boolean activo);

    ProductoDTO obtenerPorId(Long idProducto);

    ProductoDTO obtenerPorCodigo(String codigo);

    List<ProductoDTO> listarTodos();

    List<ProductoDTO> listarActivos();

    List<ProductoDTO> listarPorTipo(TipoProducto tipoProducto);

    void eliminar(Long idProducto);
}
