package cl.oursour.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

// Crea y valida los tokens JWT.
// Un token tiene 3 partes separadas por puntos: cabecera.datos.firma
// La firma se hace con la clave secreta: si alguien cambia los datos, la firma ya no calza.
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracion;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion}") long expiracion) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.expiracion = expiracion;
    }

    // El token lleva el correo (subject) y el rol del usuario
    public String generarToken(String mail, String rol) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(mail)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracion))
                .signWith(clave)
                .compact();
    }

    // Devuelve los datos del token, o null si la firma no calza o ya expiró
    public Claims leerToken(String token) {
        try {
            return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
