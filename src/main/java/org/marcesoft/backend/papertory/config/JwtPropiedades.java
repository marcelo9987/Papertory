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
}
