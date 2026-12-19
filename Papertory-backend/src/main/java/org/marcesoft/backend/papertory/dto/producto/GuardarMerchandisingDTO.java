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
        @NotBlank(message = "{validacion.producto.nombre.obligatorio}")
        @Size(max = 100, message = "{validacion.nombre.largo}")
        String nombre,

        @NotBlank(message = "{validacion.producto.descripcion.obligatoria}")
        @Size(max = 200, message = "{validacion.descripcion.larga}")
        String descripcion,

        @NotBlank(message = "{validacion.producto.codigo.obligatorio}")
        @Size(max = 50, message = "{validacion.codigo.largo}")
        String codigo,

        @Size(max = 20, message = "{validacion.talla.larga}")
        String talla,

        @NotNull(message = "{validacion.color.obligatorio}")
        ColorMerchandising color,

        @NotNull(message = "{validacion.precio.obligatorio}")
        @DecimalMin(value = "0.00", message = "{validacion.precio.negativo}")
        BigDecimal precio,

        @NotNull(message = "{validacion.iva.obligatorio}")
        @DecimalMin(value = "0.00", message = "{validacion.iva.minimo}")
        @DecimalMax(value = "100.00", message = "{validacion.iva.maximo}")
        BigDecimal iva
) {
}
