package com.beaconfire.employeeservice.config;


import com.beaconfire.employeeservice.security.JwtFilter;
import com.beaconfire.employeeservice.security.JwtProvider;
import com.beaconfire.employeeservice.security.JwtAuthEntryPoint;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtProvider jwtProvider;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;

    public SecurityConfig(JwtProvider jwtProvider, JwtAuthEntryPoint jwtAuthEntryPoint) {
        this.jwtProvider = jwtProvider;
        this.jwtAuthEntryPoint = jwtAuthEntryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()
                .csrf().disable()
                .authorizeHttpRequests()
                .antMatchers(
                        "/employee-service/swagger-ui/**",
                        "/employee-service/swagger-ui.html",
                        "/employee-service/v3/api-docs/**"
                ).permitAll()
                .antMatchers(HttpMethod.GET, "/employee/all").hasAuthority("HR")
                .antMatchers(HttpMethod.GET, "/employee/search").hasAuthority("HR")
                .antMatchers(HttpMethod.GET, "/employee/*").hasAnyAuthority("EMPLOYEE", "HR")
                .antMatchers(HttpMethod.PATCH, "/employee/*").hasAnyAuthority("EMPLOYEE", "HR")
                .anyRequest().authenticated()
                .and()
                .exceptionHandling()
                .authenticationEntryPoint(jwtAuthEntryPoint)
                .and()
                .addFilterBefore(new JwtFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }



}
