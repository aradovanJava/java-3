package hr.radovan.spring.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * Izdavanje i provjera JWT tokena (jjwt 0.12.x).
 *
 * Access token  — kratkog vijeka, šalje se uz svaki API zahtjev.
 * Refresh token — dugog vijeka, služi samo za izdavanje novog access tokena.
 *
 * Tip tokena razlikujemo claimom "type" (access / refresh).
 */
@Component
public class JwtService {

    private final SecretKey kljuc;
    private final long accessMs;
    private final long refreshMs;

    public JwtService(
            @Value("${app.jwt.secret:promijeni-ovaj-tajni-kljuc-od-bar-32-znaka!!}") String secret,
            @Value("${app.jwt.access-min:15}") long accessMin,
            @Value("${app.jwt.refresh-days:7}") long refreshDays) {
        this.kljuc = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMs = accessMin * 60_000L;
        this.refreshMs = refreshDays * 24 * 60 * 60_000L;
    }

    public String izdajAccess(String username, List<String> role) {
        return izdaj(username, "access", role, accessMs);
    }

    public String izdajRefresh(String username) {
        return izdaj(username, "refresh", List.of(), refreshMs);
    }

    private String izdaj(String username, String tip, List<String> role, long trajanjeMs) {
        Date sada = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("type", tip)
                .claim("roles", role)
                .issuedAt(sada)
                .expiration(new Date(sada.getTime() + trajanjeMs))
                .signWith(kljuc)
                .compact();
    }

    /** Provjeri potpis i istek; vrati claimove. Baca iznimku ako token nije valjan. */
    public Claims procitaj(String token) {
        return Jwts.parser()
                .verifyWith(kljuc)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean jeTip(Claims claims, String tip) {
        return tip.equals(claims.get("type", String.class));
    }

    @SuppressWarnings("unchecked")
    public List<String> role(Claims claims) {
        Object r = claims.get("roles");
        return r instanceof List<?> list ? (List<String>) list : List.of();
    }
}
