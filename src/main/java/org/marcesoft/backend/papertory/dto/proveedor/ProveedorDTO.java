package org.marcesoft.backend.papertory.dto.proveedor;

/**
 * Representación de un proveedor.
 */
public record ProveedorDTO(
        Long idProveedor,
        String nombre,
        String email,
        String telefono,
        String direccion,
        String pais,
        String vatid
) {
}
