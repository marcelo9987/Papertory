package org.marcesoft.backend.papertory.dto.evento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para crear o actualizar un evento.
 */
public record GuardarEventoDTO(
        @NotBlank(message = "{validacion.evento.nombre.obligatorio}")
        @Size(max = 150, message = "{validacion.evento.nombre.largo}")
        String nombre,

        @NotNull(message = "{validacion.evento.fecha.obligatoria}")
        LocalDate fecha
) {
}
