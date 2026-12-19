package org.marcesoft.backend.papertory.validacion;

import java.nio.charset.StandardCharsets;

/**
 * Límites de longitud de las contraseñas.
 * <p>
 * BCrypt solo procesa los primeros 72 bytes de la contraseña, y Spring Security rechaza con una
 * excepción las que ocupan más. El límite es en bytes UTF-8, no en caracteres: las letras con tilde,
 * la ñ y otros símbolos ocupan 2 o más bytes.
 */
public final class ReglasContrasena {

    public static final int MINIMO_CARACTERES = 8;
    public static final int MAXIMO_BYTES = 72;

    private ReglasContrasena() {
    }

    public static boolean superaMaximoBytes(String contrasena) {
        return contrasena.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES;
    }
}
