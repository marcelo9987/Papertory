package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada ante conflictos de unicidad, stock insuficiente o restricciones de inmutabilidad.
 */
public class ConflictoEstadoExcepcion extends PapertoryExcepcion {

    public ConflictoEstadoExcepcion(String mensaje) {
        super(mensaje);
    }

    public ConflictoEstadoExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
