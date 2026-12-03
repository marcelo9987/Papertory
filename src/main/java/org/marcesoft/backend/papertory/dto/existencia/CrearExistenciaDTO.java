package org.marcesoft.backend.papertory.dto.existencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Datos para registrar la recepción de una nueva existencia (remesa/lote).
 */
public record CrearExistenciaDTO(
        @NotNull(message = "El producto es obligatorio")
        Long idProducto,

        @NotNull(message = "La localización es obligatoria")
        Long idLocalizacion,

        @NotNull(message = "El proveedor es obligatorio")
        Long idProveedor,

        @PastOrPresent(message = "La fecha de entrada no puede ser futura")
        LocalDate fechaEntrada,

        @PastOrPresent(message = "La fecha de apertura no puede ser futura")
        LocalDate fechaApertura,

        @NotNull(message = "La cantidad inicial es obligatoria")
        @Positive(message = "La cantidad inicial debe ser mayor que cero")
        Integer cantidadInicial
) {
}
