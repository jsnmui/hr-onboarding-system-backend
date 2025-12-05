package com.beaconfire.employeeservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;

@Component
public class JwtProvider {

    private final String jwtSecret;

    private SecretKey secretKey;

    public JwtProvider(@Value("${jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public Optional<AuthUserDetail> resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(jwtSecret) // <- FIX: use secretKey
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject();
            String roleClaim = claims.get("role", String.class);
            String role = roleClaim.toUpperCase();

            return Optional.of(new AuthUserDetail(
                    username,
                    null,
                    true,
                    true,
                    true,
                    true,
                    Collections.singletonList(new SimpleGrantedAuthority(role))
            ));
        }

        return Optional.empty();
    }
}
