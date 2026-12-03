package org.marcesoft.backend.papertory.modelo.enums;

import java.util.Arrays;

/**
 * Contrato para enumerados de dominio asociados a un literal persistido en PostgreSQL.
 */
public interface EnumConCodigo {

    String getCodigo();

    static <E extends Enum<E> & EnumConCodigo> E desdeCodigo(Class<E> tipoEnum, String codigo) {
        if (codigo == null) {
            return null;
        }
        return Arrays.stream(tipoEnum.getEnumConstants())
                .filter(e -> e.getCodigo().equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Valor desconocido '" + codigo + "' para el enumerado " + tipoEnum.getSimpleName()));
    }
}
