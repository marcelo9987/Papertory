package org.marcesoft.backend.papertory.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.marcesoft.backend.papertory.config.JwtPropiedades;
import org.marcesoft.backend.papertory.modelo.Usuario;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Servicio encargado de generar y verificar tokens JWT stateless con los claims de rol e identidad.
 */
@Service
public class JwtServicio {

    private final JwtPropiedades propiedades;
    private final SecretKey claveFirma;

    public JwtServicio(JwtPropiedades propiedades) {
        this.propiedades = propiedades;
        byte[] bytesClave = Decoders.BASE64.decode(propiedades.secreto());
        this.claveFirma = Keys.hmacShaKeyFor(bytesClave);
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + propiedades.expiracionMs());

        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("idUsuario", usuario.getIdUsuario())
                .claim("rol", usuario.getRol().getCodigo())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(claveFirma)
                .compact();
    }

    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }

    public Long extraerIdUsuario(String token) {
        return extraerClaims(token).get("idUsuario", Long.class);
    }

    public boolean esTokenValido(String token, String correoEsperado) {
        try {
            Claims claims = extraerClaims(token);
            Date expiracion = claims.getExpiration();
            return correoEsperado.equals(claims.getSubject())
                    && expiracion != null
                    && expiracion.after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpiracionMs() {
        return propiedades.expiracionMs();
    }

    private Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(claveFirma)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
