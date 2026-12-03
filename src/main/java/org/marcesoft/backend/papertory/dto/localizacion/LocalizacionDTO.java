package org.marcesoft.backend.papertory.dto.localizacion;

/**
 * Representación de una localización.
 */
public record LocalizacionDTO(
        Long idLocalizacion,
        String nombre,
        String descripcion
) {
}
