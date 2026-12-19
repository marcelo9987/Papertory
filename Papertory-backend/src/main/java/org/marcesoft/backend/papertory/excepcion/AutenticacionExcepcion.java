package org.marcesoft.backend.papertory.excepcion;

/**
 * Excepción lanzada cuando fallan las credenciales o el usuario está desactivado/anonimizado.
 */
public class AutenticacionExcepcion extends PapertoryExcepcion {

    public AutenticacionExcepcion(String clave, Object... argumentos) {
        super(clave, argumentos);
    }
}
