package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Tipo Hibernate para el ENUM PostgreSQL {@code usuario_rol}.
 */
public class RolUsuarioType extends AbstractPostgresEnumType<RolUsuario> {

    public RolUsuarioType() {
        super(RolUsuario.class);
    }
}
