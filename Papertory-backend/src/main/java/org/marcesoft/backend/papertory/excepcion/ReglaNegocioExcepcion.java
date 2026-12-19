package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada cuando una operación incumple una regla de negocio o validación de dominio.
 */
public class ReglaNegocioExcepcion extends PapertoryExcepcion {

    public ReglaNegocioExcepcion(String clave, Object... argumentos) {
        super(clave, argumentos);
    }

    public ReglaNegocioExcepcion(Throwable causa, String clave, Object... argumentos) {
        super(causa, clave, argumentos);
    }
}
