package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Tipo Hibernate para el ENUM PostgreSQL {@code movimiento_tipo}.
 */
public class TipoMovimientoType extends AbstractPostgresEnumType<TipoMovimiento> {

    public TipoMovimientoType() {
        super(TipoMovimiento.class);
    }
}
