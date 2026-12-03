package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Colores permitidos para artículos de merchandising según la restricción {@code ck_merchandising_color}.
 */
public enum ColorMerchandising implements EnumConCodigo {
    BLANCO("blanco"),
    NEGRO("negro"),
    AZUL("azul"),
    ROJO("rojo"),
    VERDE("verde"),
    AMARILLO("amarillo"),
    GRIS("gris");

    private final String codigo;

    ColorMerchandising(String codigo) {
        this.codigo = codigo;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public static ColorMerchandising desdeCodigo(String codigo) {
        return EnumConCodigo.desdeCodigo(ColorMerchandising.class, codigo);
    }
}
