package org.example.authserver.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Date;

@Component
public class JwtProvider {
    @Value("${jwt.secret}")
    private String secretKey;
    private final long expirationMs = 3600000; // 1 hour

    public String generateToken(Long userId, String role, String username) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))         // user ID as 'sub'
                .claim("role", role)                         // user's role
                .claim("username", username)                 // add this line
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    public String validateTokenAndGetUsername(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
    @PostConstruct
    public void init() {
        System.out.println(">>> JWT_SECRET in use: " + secretKey);
    }


}


