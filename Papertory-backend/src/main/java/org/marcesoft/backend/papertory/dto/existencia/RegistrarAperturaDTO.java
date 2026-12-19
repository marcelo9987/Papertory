package org.marcesoft.backend.papertory.dto.existencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/**
 * Datos para registrar la fecha de apertura de una existencia previamente cerrada.
 */
public record RegistrarAperturaDTO(
        @NotNull(message = "{validacion.fecha-apertura.obligatoria}")
        @PastOrPresent(message = "{validacion.fecha-apertura.futura}")
        LocalDate fechaApertura
) {
}
