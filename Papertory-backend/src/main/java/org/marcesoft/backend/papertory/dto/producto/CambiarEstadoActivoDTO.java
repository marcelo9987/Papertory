package org.marcesoft.backend.papertory.dto.producto;

import jakarta.validation.constraints.NotNull;

/**
 * Datos para activar o desactivar un producto del catálogo.
 */
public record CambiarEstadoActivoDTO(
        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {
}
