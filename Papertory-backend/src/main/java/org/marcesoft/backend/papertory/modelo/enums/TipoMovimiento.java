package org.marcesoft.backend.papertory.modelo.enums;

/**
 * Tipos de movimiento de stock correspondientes al tipo ENUM {@code movimiento_tipo}.
 */
public enum TipoMovimiento implements EnumConCodigo {
    DEVOLUCION("devolucion", true, false),
    SALIDA("salida", false, false),
    AJUSTE_ENTRADA("ajuste_entrada", true, true),
    AJUSTE_SALIDA("ajuste_salida", false, true),
    PERDIDA("perdida", false, false);

    private final String codigo;
    private final boolean incremento;
    private final boolean ajuste;

    TipoMovimiento(String codigo, boolean incremento, boolean ajuste) {
        this.codigo = codigo;
        this.incremento = incremento;
        this.ajuste = ajuste;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    /**
     * Indica si el movimiento aumenta la cantidad actual de la existencia.
     */
    public boolean esIncremento() {
        return incremento;
    }

    /**
     * Indica si el movimiento reduce la cantidad actual de la existencia.
     */
    public boolean esDecremento() {
        return !incremento;
    }

    /**
     * Indica si el movimiento es un ajuste corrector.
     */
    public boolean esAjuste() {
        return ajuste;
    }

    public static TipoMovimiento desdeCodigo(String codigo) {
        return EnumConCodigo.desdeCodigo(TipoMovimiento.class, codigo);
    }
}
