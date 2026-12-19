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
        @NotNull(message = "{validacion.existencia.obligatoria}")
        Long idExistencia,

        Long idEvento,

        @PastOrPresent(message = "{validacion.movimiento.fecha.futura}")
        LocalDate fecha,

        @NotNull(message = "{validacion.cantidad.obligatoria}")
        @Positive(message = "{validacion.cantidad.positiva}")
        Integer cantidad,

        @NotNull(message = "{validacion.movimiento.tipo.obligatorio}")
        TipoMovimiento tipo
) {
}
