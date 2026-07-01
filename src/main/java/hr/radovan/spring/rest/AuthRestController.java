package hr.radovan.spring.rest;

import hr.radovan.spring.dto.LoginZahtjev;
import hr.radovan.spring.dto.RefreshZahtjev;
import hr.radovan.spring.dto.TokenOdgovor;
import hr.radovan.spring.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST prijava i obnova tokena.
 *
 * POST /api/login   { "username": "...", "password": "..." }  -> access + refresh
 * POST /api/refresh { "refreshToken": "..." }                 -> novi access
 *
 * Obje rute su javne (permitAll u SecurityConfig).
 */
@RestController
@RequestMapping("/api")
public class AuthRestController {

    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthRestController(AuthenticationManager authManager, JwtService jwt) {
        this.authManager = authManager;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenOdgovor> login(@RequestBody LoginZahtjev zahtjev) {
        // provjeri korisničko ime i lozinku
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(zahtjev.username(), zahtjev.password()));

        List<String> role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String access = jwt.izdajAccess(auth.getName(), role);
        String refresh = jwt.izdajRefresh(auth.getName());
        return ResponseEntity.ok(new TokenOdgovor(access, refresh));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshZahtjev zahtjev) {
        try {
            Claims claims = jwt.procitaj(zahtjev.refreshToken());
            if (!jwt.jeTip(claims, "refresh")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Token nije refresh token.");
            }
            // izdaj novi access (role se mogu ponovno učitati iz baze; ovdje demo prazno)
            String noviAccess = jwt.izdajAccess(claims.getSubject(), List.of());
            String noviRefresh = jwt.izdajRefresh(claims.getSubject());
            return ResponseEntity.ok(new TokenOdgovor(noviAccess, noviRefresh));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Nevažeći ili istekao refresh token.");
        }
    }
}
