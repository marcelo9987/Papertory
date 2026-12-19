package org.marcesoft.backend.papertory.dto.existencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Datos para registrar la recepción de una nueva existencia (remesa/lote).
 */
public record CrearExistenciaDTO(
        @NotNull(message = "{validacion.producto.obligatorio}")
        Long idProducto,

        @NotNull(message = "{validacion.localizacion.obligatoria}")
        Long idLocalizacion,

        @NotNull(message = "{validacion.proveedor.obligatorio}")
        Long idProveedor,

        @PastOrPresent(message = "{validacion.fecha-entrada.futura}")
        LocalDate fechaEntrada,

        @PastOrPresent(message = "{validacion.fecha-apertura.futura}")
        LocalDate fechaApertura,

        @NotNull(message = "{validacion.cantidad-inicial.obligatoria}")
        @Positive(message = "{validacion.cantidad-inicial.positiva}")
        Integer cantidadInicial
) {
}
