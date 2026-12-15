package org.marcesoft.backend.papertory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades de configuración para la emisión y validación de tokens JWT.
 */
@ConfigurationProperties(prefix = "papertory.seguridad.jwt")
public record JwtPropiedades(
        String secreto,
        long expiracionMs
) {

    public JwtPropiedades {
        // Si la variable no está definida, Spring deja el texto "${PAPERTORY_JWT_SECRETO}" sin resolver
        // y el fallo posterior ("Illegal base64 character") no indica la causa real.
        if (secreto == null || secreto.isBlank() || secreto.startsWith("${")) {
            throw new IllegalStateException(
                    "Falta PAPERTORY_JWT_SECRETO: defínela en el fichero .env (ver .env.example) "
                            + "o como variable de entorno");
        }
    }
}
