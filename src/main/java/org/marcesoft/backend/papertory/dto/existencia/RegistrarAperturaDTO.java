package org.marcesoft.backend.papertory.dto.existencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/**
 * Datos para registrar la fecha de apertura de una existencia previamente cerrada.
 */
public record RegistrarAperturaDTO(
        @NotNull(message = "La fecha de apertura es obligatoria")
        @PastOrPresent(message = "La fecha de apertura no puede ser futura")
        LocalDate fechaApertura
) {
}
