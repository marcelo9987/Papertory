package org.marcesoft.backend.papertory.dto.evento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para crear o actualizar un evento.
 */
public record GuardarEventoDTO(
        @NotBlank(message = "El nombre del evento es obligatorio")
        @Size(max = 150, message = "El nombre del evento no puede superar los 150 caracteres")
        String nombre,

        @NotNull(message = "La fecha del evento es obligatoria")
        LocalDate fecha
) {
}
