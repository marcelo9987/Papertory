package org.marcesoft.backend.papertory.fachada;

import jakarta.validation.Valid;
import org.marcesoft.backend.papertory.dto.proveedor.GuardarProveedorDTO;
import org.marcesoft.backend.papertory.dto.proveedor.ProveedorDTO;

import java.util.List;

/**
 * Fachada de gestión de proveedores.
 */
public interface FachadaProveedor {

    ProveedorDTO crear(@Valid GuardarProveedorDTO dto);

    ProveedorDTO obtenerPorId(Long idProveedor);

    ProveedorDTO obtenerPorVatid(String vatid);

    List<ProveedorDTO> listarTodos();

    ProveedorDTO actualizar(Long idProveedor, @Valid GuardarProveedorDTO dto);

    void eliminar(Long idProveedor);
}
