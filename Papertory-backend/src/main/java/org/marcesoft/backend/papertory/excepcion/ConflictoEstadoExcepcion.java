package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada ante conflictos de unicidad, stock insuficiente o restricciones de inmutabilidad.
 */
public class ConflictoEstadoExcepcion extends PapertoryExcepcion {

    public ConflictoEstadoExcepcion(String clave, Object... argumentos) {
        super(clave, argumentos);
    }

    public ConflictoEstadoExcepcion(Throwable causa, String clave, Object... argumentos) {
        super(causa, clave, argumentos);
    }
}
