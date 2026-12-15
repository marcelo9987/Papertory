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
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción del producto es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        @NotBlank(message = "El código del producto es obligatorio")
        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigo,

        @NotBlank(message = "El tipo de material promocional es obligatorio")
        @Size(max = 50, message = "El tipo no puede superar los 50 caracteres")
        String tipo,

        @NotNull(message = "La anchura en milímetros es obligatoria")
        @DecimalMin(value = "0.01", message = "La anchura debe ser mayor que cero")
        BigDecimal ancho,

        @NotNull(message = "La altura en milímetros es obligatoria")
        @DecimalMin(value = "0.01", message = "La altura debe ser mayor que cero")
        BigDecimal alto
) {
}
