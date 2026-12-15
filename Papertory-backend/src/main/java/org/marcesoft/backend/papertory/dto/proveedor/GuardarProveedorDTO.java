package org.marcesoft.backend.papertory.dto.proveedor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar un proveedor.
 */
public record GuardarProveedorDTO(
        @NotBlank(message = "El nombre del proveedor es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El email del proveedor es obligatorio")
        @Email(message = "El email del proveedor no es válido")
        @Size(max = 254, message = "El email no puede superar los 254 caracteres")
        String email,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
        String telefono,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
        String direccion,

        @NotBlank(message = "El país es obligatorio")
        @Size(max = 100, message = "El país no puede superar los 100 caracteres")
        String pais,

        @NotBlank(message = "El VAT ID es obligatorio")
        @Size(max = 30, message = "El VAT ID no puede superar los 30 caracteres")
        String vatid
) {
}
