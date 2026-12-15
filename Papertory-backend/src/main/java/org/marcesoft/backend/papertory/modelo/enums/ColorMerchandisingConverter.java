package org.marcesoft.backend.papertory.modelo.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Conversor JPA para persistir {@link ColorMerchandising} como cadena en la columna VARCHAR(30).
 */
@Converter
public class ColorMerchandisingConverter implements AttributeConverter<ColorMerchandising, String> {

    @Override
    public String convertToDatabaseColumn(ColorMerchandising attribute) {
        return attribute != null ? attribute.getCodigo() : null;
    }

    @Override
    public ColorMerchandising convertToEntityAttribute(String dbData) {
        return ColorMerchandising.desdeCodigo(dbData);
    }
}
