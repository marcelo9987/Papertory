package org.marcesoft.backend.papertory.dto.evento;

import java.time.LocalDate;

/**
 * Representación de un evento.
 */
public record EventoDTO(
        Long idEvento,
        String nombre,
        LocalDate fecha
) {
}
