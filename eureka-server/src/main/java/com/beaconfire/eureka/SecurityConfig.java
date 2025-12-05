package com.beaconfire.eureka;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests(auth -> auth
                        .antMatchers("/eureka/**").permitAll()
                        .anyRequest().authenticated()
                )
                .csrf().disable()
                .httpBasic(); // enable basic auth

        return http.build();
    }
}
