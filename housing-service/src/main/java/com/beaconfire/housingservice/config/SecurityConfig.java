package com.beaconfire.housingservice.config;

import com.beaconfire.housingservice.security.JwtFilter;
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

  // This method is used to configure the security of the application
  // Since we are attaching jwt to a request header manually, we don't need to worry about csrf
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.cors()
        .and()
        .csrf()
        .disable()
        .addFilterAfter(jwtFilter, UsernamePasswordAuthenticationFilter.class)
        .authorizeRequests()
        .antMatchers(HttpMethod.GET, "/facility/report/**")
        .hasAnyAuthority("EMPLOYEE", "HR")
        .antMatchers(HttpMethod.POST, "/facility/report/*")
        .hasAnyAuthority("EMPLOYEE")
        .antMatchers(HttpMethod.PUT, "/facility/report/proceed/*")
        .hasAnyAuthority("HR")
        .antMatchers(HttpMethod.POST, "/facility/comment/*")
        .hasAnyAuthority("EMPLOYEE", "HR")
        .antMatchers(HttpMethod.PUT, "/facility/comment/*")
        .hasAnyAuthority("EMPLOYEE", "HR")
        .antMatchers(HttpMethod.GET, "/facility/*")
        .hasAnyAuthority("EMPLOYEE", "HR")
        .antMatchers(HttpMethod.GET, "/house")
        .hasAnyAuthority("HR")
        .antMatchers(HttpMethod.GET, "/house/*")
        .hasAnyAuthority("EMPLOYEE", "HR")
        .antMatchers(HttpMethod.POST, "/house")
        .hasAnyAuthority("HR")
        .antMatchers(HttpMethod.DELETE, "/house")
        .hasAnyAuthority("HR")
        .antMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/**")
        .permitAll()
        .anyRequest()
        .authenticated();
    return http.build();
  }
}
