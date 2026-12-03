package org.example.biblioapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class ApiSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .authorizeHttpRequests(auth -> auth
                        // Endpoint público de autenticación para obtener token (si implementas login API)
                        .requestMatchers("/api/auth/**").permitAll()
                        // Al menos 3 endpoints/rutas securizadas bajo /api/**
                        .requestMatchers(
                                "/api/prestamos",
                                "/api/prestamos/**",
                                "/api/usuarios",
                                "/api/usuarios/**",
                                "/api/libros",
                                "/api/libros/**"
                        ).authenticated()
                        .anyRequest().authenticated()
                );

        // Aquí enchufarás tu filtro de validación de Token / JWT o .oauth2ResourceServer(...)
        return http.build();
    }
}
