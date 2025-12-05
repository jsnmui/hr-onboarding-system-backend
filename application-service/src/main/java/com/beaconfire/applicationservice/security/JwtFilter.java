package com.beaconfire.applicationservice.security;

import com.beaconfire.applicationservice.dto.ServiceResponse;
import com.beaconfire.applicationservice.dto.DataResponse;
import com.beaconfire.applicationservice.exception.UserNotLoggedInException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            Optional<AuthUserDetail> authUserDetailOptional = jwtProvider.resolveToken(request);

            if (authUserDetailOptional.isPresent()) {
                AuthUserDetail authUserDetail = authUserDetailOptional.get();

                // Store token into ThreadLocal for Feign
                String token = jwtProvider.getRawToken(request);
                AuthUtil.setCurrentToken(token);

                // Set authentication into Spring Security context
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                authUserDetail.getUsername(),
                                null,
                                authUserDetail.getAuthorities()
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);

        } catch (UserNotLoggedInException ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            DataResponse dataResponse = DataResponse.builder()
                    .statusCode(401)
                    .serviceStatus(ServiceResponse.builder()
                            .success(false)
                            .message(ex.getMessage())
                            .build())
                    .build();

            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(dataResponse);
            response.getWriter().write(json);
            response.getWriter().flush();

        } finally {
            // Prevent memory leak in thread reuse environments
            AuthUtil.clear();
        }
    }
}
