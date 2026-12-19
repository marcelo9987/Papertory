package org.marcesoft.backend.papertory.dto.producto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos para crear o actualizar un producto de tipo material promocional.
 */
public record GuardarMaterialPromocionalDTO(
        @NotBlank(message = "{validacion.producto.nombre.obligatorio}")
        @Size(max = 100, message = "{validacion.nombre.largo}")
        String nombre,

        @NotBlank(message = "{validacion.producto.descripcion.obligatoria}")
        @Size(max = 200, message = "{validacion.descripcion.larga}")
        String descripcion,

        @NotBlank(message = "{validacion.producto.codigo.obligatorio}")
        @Size(max = 50, message = "{validacion.codigo.largo}")
        String codigo,

        @NotBlank(message = "{validacion.material.tipo.obligatorio}")
        @Size(max = 50, message = "{validacion.tipo.largo}")
        String tipo,

        @NotNull(message = "{validacion.ancho.obligatorio}")
        @DecimalMin(value = "0.01", message = "{validacion.ancho.positivo}")
        BigDecimal ancho,

        @NotNull(message = "{validacion.alto.obligatorio}")
        @DecimalMin(value = "0.01", message = "{validacion.alto.positivo}")
        BigDecimal alto
) {
}
