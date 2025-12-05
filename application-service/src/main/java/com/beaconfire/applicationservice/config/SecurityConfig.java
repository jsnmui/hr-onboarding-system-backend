package com.beaconfire.applicationservice.config;

import com.beaconfire.applicationservice.security.JwtFilter;
import java.util.Arrays;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private JwtFilter jwtFilter;

    @Autowired
    public void setJwtFilter(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors()
                .and()
                .csrf().disable()
                .addFilterAfter(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeRequests()
                .antMatchers("/application/test/auth").authenticated()
                .antMatchers("/application/test/role/hr").hasAuthority("HR")
                .antMatchers("/application/test/role/employee").hasAuthority("EMPLOYEE")

                // Allow any authenticated user (EMPLOYEE or USER) to initialize onboarding status, HR will redirect
                .antMatchers(HttpMethod.GET, "/application/status/**").authenticated()
                // HR only: query application list with ?status=PENDING
                .antMatchers(HttpMethod.GET, "/application").hasAuthority("HR")
                // HR and EMPLOYEE can both access specific onboarding form by employeeId
                .antMatchers(HttpMethod.GET, "/application/*").hasAnyAuthority("EMPLOYEE", "HR")
                // EMPLOYEE only: update onboarding form content
                .antMatchers(HttpMethod.PUT, "/application/*").hasAuthority("EMPLOYEE")
                // EMPLOYEE only: submit completed onboarding application
                .antMatchers(HttpMethod.POST, "/application/*/submit").hasAuthority("EMPLOYEE")
                // HR only: review or update application status (approve/reject)
                .antMatchers(HttpMethod.PUT, "/application/status/*").hasAuthority("HR")
                // HR and EMPLOYEE can both view digital document templates (read-only)
                .antMatchers(HttpMethod.GET, "/application/*/digital-documents").authenticated()
                // EMPLOYEE only: upload personal onboarding documents
                .antMatchers(HttpMethod.POST, "/application/*/documents/upload").hasAuthority("EMPLOYEE")
                // HR only: upload shared documents to DigitalDocument table
                .antMatchers(HttpMethod.POST, "/application/digital-documents/upload").hasAuthority("HR")
                // HR-only email endpoint is secured
                .antMatchers(HttpMethod.POST, "/application/status/email/*").hasAuthority("HR")
                // Default rule: all other requests must be authenticated
                .anyRequest().authenticated();
        return http.build();
    }
}
