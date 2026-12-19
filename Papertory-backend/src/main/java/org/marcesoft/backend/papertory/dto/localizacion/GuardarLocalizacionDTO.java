package org.marcesoft.backend.papertory.dto.localizacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar una localización.
 */
public record GuardarLocalizacionDTO(
        @NotBlank(message = "{validacion.localizacion.nombre.obligatorio}")
        @Size(max = 100, message = "{validacion.nombre.largo}")
        String nombre,

        @NotBlank(message = "{validacion.descripcion.obligatoria}")
        @Size(max = 200, message = "{validacion.descripcion.larga}")
        String descripcion
) {
}
