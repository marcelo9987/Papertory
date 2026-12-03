package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Discriminador de subclases de producto correspondiente al tipo ENUM {@code producto_tipo}.
 */
public enum TipoProducto implements EnumConCodigo {
    MATERIAL_PROMOCIONAL("material_promocional"),
    MERCHANDISING("merchandising");

    private final String codigo;

    TipoProducto(String codigo) {
        this.codigo = codigo;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public static TipoProducto desdeCodigo(String codigo) {
        return EnumConCodigo.desdeCodigo(TipoProducto.class, codigo);
    }
}
