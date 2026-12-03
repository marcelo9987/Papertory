package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Tipo Hibernate para el ENUM PostgreSQL {@code producto_tipo}.
 */
public class TipoProductoType extends AbstractPostgresEnumType<TipoProducto> {

    public TipoProductoType() {
        super(TipoProducto.class);
    }
}
