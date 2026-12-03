package org.marcesoft.backend.papertory.dto.movimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import org.marcesoft.backend.papertory.modelo.enums.TipoMovimiento;

import java.time.LocalDate;

/**
 * Datos para registrar un movimiento de ajuste que corrige un movimiento previo.
 * Hereda automáticamente la existencia y el evento (si lo tuviera) del movimiento original.
 */
public record RegistrarAjusteMovimientoDTO(
        @NotNull(message = "El movimiento original a corregir es obligatorio")
        Long idMovimientoOriginal,

        @PastOrPresent(message = "La fecha del ajuste no puede ser futura")
        LocalDate fecha,

        @NotNull(message = "La cantidad del ajuste es obligatoria")
        @Positive(message = "La cantidad del ajuste debe ser mayor que cero")
        Integer cantidad,

        @NotNull(message = "El tipo de ajuste es obligatorio (ajuste_entrada o ajuste_salida)")
        TipoMovimiento tipo
) {
}
