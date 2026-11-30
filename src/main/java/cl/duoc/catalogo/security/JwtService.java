package cl.duoc.catalogo.security;

import cl.duoc.catalogo.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey clave;
    private final long expiracionMs;
    private final long sesionMaximaMs;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-ms}") long expiracionMs,
                      @Value("${jwt.sesion-maxima-ms}") long sesionMaximaMs) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionMs = expiracionMs;
        this.sesionMaximaMs = sesionMaximaMs;
    }

    // Token del login: la sesión empieza ahora.
    public String generar(Usuario usuario) {
        return generar(usuario, System.currentTimeMillis());
    }

    // "inicio" es el momento del login y se conserva al renovar.
    public String generar(Usuario usuario, long inicio) {
        long ahora = System.currentTimeMillis();
        // El token nunca dura más allá de la duración máxima de la sesión.
        long vence = Math.min(ahora + expiracionMs, inicio + sesionMaximaMs);
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("rol", usuario.getRol())
                .claim("inicio", inicio)
                .issuedAt(new Date(ahora))
                .expiration(new Date(vence))
                .signWith(clave)
                .compact();
    }

    public long inicioSesion(Claims datos) {
        // La librería puede leer el número como Double o Long: por eso se usa Number.
        if (datos.get("inicio") instanceof Number inicio) {
            return inicio.longValue();
        }
        // Los tokens anteriores no traían "inicio": se usa su fecha de creación.
        return datos.getIssuedAt().getTime();
    }

    public boolean puedeRenovar(long inicio) {
        return System.currentTimeMillis() < inicio + sesionMaximaMs;
    }

    // Lanza JwtException si la firma no es válida o el token venció.
    public Claims leer(String token) {
        return Jwts.parser().verifyWith(clave).build()
                .parseSignedClaims(token).getPayload();
    }
}
