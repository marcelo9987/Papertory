package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Roles de aplicación correspondientes al tipo ENUM {@code usuario_rol}.
 */
public enum RolUsuario implements EnumConCodigo {
    ADMIN("admin"),
    OPERADOR("operador");

    private final String codigo;

    RolUsuario(String codigo) {
        this.codigo = codigo;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public static RolUsuario desdeCodigo(String codigo) {
        return EnumConCodigo.desdeCodigo(RolUsuario.class, codigo);
    }
}
