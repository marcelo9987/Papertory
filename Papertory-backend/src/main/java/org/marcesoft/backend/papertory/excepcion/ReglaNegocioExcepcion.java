package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada cuando una operación incumple una regla de negocio o validación de dominio.
 */
public class ReglaNegocioExcepcion extends PapertoryExcepcion {

    public ReglaNegocioExcepcion(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
