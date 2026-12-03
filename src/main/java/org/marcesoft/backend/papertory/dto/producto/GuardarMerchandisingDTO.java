package org.marcesoft.backend.papertory.dto.producto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.marcesoft.backend.papertory.modelo.enums.ColorMerchandising;

import java.math.BigDecimal;

/**
 * Datos para crear o actualizar un producto de tipo merchandising.
 */
public record GuardarMerchandisingDTO(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción del producto es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        @NotBlank(message = "El código del producto es obligatorio")
        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigo,

        @Size(max = 20, message = "La talla no puede superar los 20 caracteres")
        String talla,

        @NotNull(message = "El color es obligatorio")
        ColorMerchandising color,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        BigDecimal precio,

        @NotNull(message = "El porcentaje de IVA es obligatorio")
        @DecimalMin(value = "0.00", message = "El IVA no puede ser menor que 0")
        @DecimalMax(value = "100.00", message = "El IVA no puede ser mayor que 100")
        BigDecimal iva
) {
}
