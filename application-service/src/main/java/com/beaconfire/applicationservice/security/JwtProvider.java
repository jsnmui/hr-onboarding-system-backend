package com.beaconfire.applicationservice.security;

import com.beaconfire.applicationservice.exception.InvalidTokenException;
import com.beaconfire.applicationservice.exception.TokenExpiredException;
import com.beaconfire.applicationservice.exception.UserNotLoggedInException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    @Value("${jwt.secret}")
    private String secretKey;

    public Optional<AuthUserDetail> resolveToken(HttpServletRequest request) {
        String prefixedToken = request.getHeader("Authorization");

        if (prefixedToken == null || !prefixedToken.startsWith("Bearer ")) {
            throw new UserNotLoggedInException("Missing or malformed Authorization header");
        }

        String token = prefixedToken.substring(7); // remove "Bearer "

        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject(); // JWT sub field stores username
            String role = claims.get("role", String.class);

            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority(role));

            return Optional.of(
                    AuthUserDetail.builder()
                            .username(username)
                            .authorities(authorities)
                            .build()
            );

        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Token has expired", e);
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid JWT token", e);
        }
    }

    /**
     * Extract the raw JWT token string from the Authorization header.
     *
     * @param request the incoming HTTP request
     * @return the token string without "Bearer " prefix, or null if missing/invalid
     */
    public String getRawToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // Remove "Bearer " prefix
        }
        return null;
    }
}