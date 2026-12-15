package org.marcesoft.backend.papertory.dto.movimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;

import java.time.LocalDate;

/**
 * Datos para registrar un nuevo movimiento de stock sobre una existencia.
 */
public record RegistrarMovimientoDTO(
        @NotNull(message = "La existencia es obligatoria")
        Long idExistencia,

        Long idEvento,

        @PastOrPresent(message = "La fecha del movimiento no puede ser futura")
        LocalDate fecha,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        Integer cantidad,

        @NotNull(message = "El tipo de movimiento es obligatorio")
        TipoMovimiento tipo
) {
}
