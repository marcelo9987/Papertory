package org.marcesoft.backend.papertory.dto.localizacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar una localización.
 */
public record GuardarLocalizacionDTO(
        @NotBlank(message = "El nombre de la localización es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion
) {
}
