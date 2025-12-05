package com.beaconfire.housingservice.security;

import com.beaconfire.housingservice.exception.UserNotLoggedInException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

  @Value("${jwt.secret}")
  private String key;

  // resolves the token -> use the information in the token to create a userDetail object
  public Optional<AuthUserDetail> resolveToken(HttpServletRequest request) {
    String prefixedToken =
        request.getHeader("Authorization"); // extract token value by key "Authorization"

    // Check if header is missing or doesn't start with "Bearer "
    if (prefixedToken == null || !prefixedToken.startsWith("Bearer ")) {
      throw new UserNotLoggedInException("Missing or malformed Authorization header");
    }

    String token = prefixedToken.substring(7); // remove the prefix "Bearer "

    Claims claims =
        Jwts.parser()
            .setSigningKey(key)
            .parseClaimsJws(token)
            .getBody(); // decode

    String username = claims.getSubject();

    // Add role from JWT claims
    String role = claims.get("role", String.class);
    List<GrantedAuthority> authorities = new ArrayList<>();
    authorities.add(new SimpleGrantedAuthority(role));

    // return a userDetail object with the roles the user has
    return Optional.of(
        AuthUserDetail.builder().username(username).authorities(authorities).build());
  }
}
