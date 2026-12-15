package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada cuando una entidad solicitada no existe.
 */
public class RecursoNoEncontradoExcepcion extends PapertoryExcepcion {

    public RecursoNoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }
}
