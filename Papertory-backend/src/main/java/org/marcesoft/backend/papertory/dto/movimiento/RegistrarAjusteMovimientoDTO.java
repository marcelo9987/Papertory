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
        @NotNull(message = "{validacion.ajuste.original.obligatorio}")
        Long idMovimientoOriginal,

        @PastOrPresent(message = "{validacion.ajuste.fecha.futura}")
        LocalDate fecha,

        @NotNull(message = "{validacion.ajuste.cantidad.obligatoria}")
        @Positive(message = "{validacion.ajuste.cantidad.positiva}")
        Integer cantidad,

        @NotNull(message = "{validacion.ajuste.tipo.obligatorio}")
        TipoMovimiento tipo
) {
}
