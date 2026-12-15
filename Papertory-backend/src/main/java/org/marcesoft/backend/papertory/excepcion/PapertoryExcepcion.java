package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción base para errores de dominio y aplicación en Papertory.
 */
public abstract class PapertoryExcepcion extends RuntimeException {

    protected PapertoryExcepcion(String mensaje) {
        super(mensaje);
    }

    protected PapertoryExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
