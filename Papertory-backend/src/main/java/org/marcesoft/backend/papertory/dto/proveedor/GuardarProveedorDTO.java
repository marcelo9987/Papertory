package org.marcesoft.backend.papertory.dto.proveedor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar un proveedor.
 */
public record GuardarProveedorDTO(
        @NotBlank(message = "{validacion.proveedor.nombre.obligatorio}")
        @Size(max = 100, message = "{validacion.nombre.largo}")
        String nombre,

        @NotBlank(message = "{validacion.proveedor.email.obligatorio}")
        @Email(message = "{validacion.proveedor.email.formato}")
        @Size(max = 254, message = "{validacion.email.largo}")
        String email,

        @NotBlank(message = "{validacion.telefono.obligatorio}")
        @Size(max = 30, message = "{validacion.telefono.largo}")
        String telefono,

        @NotBlank(message = "{validacion.direccion.obligatoria}")
        @Size(max = 255, message = "{validacion.direccion.larga}")
        String direccion,

        @NotBlank(message = "{validacion.pais.obligatorio}")
        @Size(max = 100, message = "{validacion.pais.largo}")
        String pais,

        @NotBlank(message = "{validacion.vatid.obligatorio}")
        @Size(max = 30, message = "{validacion.vatid.largo}")
        String vatid
) {
}
