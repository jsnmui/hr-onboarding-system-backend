package com.beaconfire.housingservice.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.beaconfire.housingservice.response.ServiceResponse;
import com.beaconfire.housingservice.dto.common.DataResponse;
import com.beaconfire.housingservice.exception.UserNotLoggedInException;
import java.io.IOException;
import java.util.Optional;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// The jwt filter that we want to add to the chain of filters of Spring Security
@Component
public class JwtFilter extends OncePerRequestFilter {

  private JwtProvider jwtProvider;

  @Autowired
  public void setJwtProvider(JwtProvider jwtProvider) {
    this.jwtProvider = jwtProvider;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI();

    // Skip JWT filter for Swagger UI, OpenAPI, and Actuator endpoints
    if (path.startsWith("/swagger-ui")
        || path.startsWith("/v3/api-docs")
        || path.startsWith("/swagger-ui.html")
        || path.startsWith("/actuator")) {
      filterChain.doFilter(request, response);
      return;
    }

    try {
      Optional<AuthUserDetail> authUserDetailOptional =
          jwtProvider.resolveToken(
              request); // extract jwt from request, generate a userdetails object

      if (authUserDetailOptional.isPresent()) {
        AuthUserDetail authUserDetail = authUserDetailOptional.get();
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                authUserDetail.getUsername(),
                null,
                authUserDetail.getAuthorities()); // generate authentication object

        SecurityContextHolder.getContext()
            .setAuthentication(authentication); // put authentication object in the secruitycontext
      }

      filterChain.doFilter(request, response);
    } catch (UserNotLoggedInException ex) {
      // Send 401 response and no continuing filter chain
      response.setStatus(401);
      response.setContentType("application/json;charset=UTF-8");

      DataResponse dataResponse =
          DataResponse.builder()
              .statusCode(401)
              .serviceStatus(
                  ServiceResponse.builder().success(false).message(ex.getMessage()).build())
              .build();

      // serialize into response
      ObjectMapper objectMapper = new ObjectMapper();
      String json = objectMapper.writeValueAsString(dataResponse);

      response.getWriter().write(json);
      response.getWriter().flush();
    }
  }
}
