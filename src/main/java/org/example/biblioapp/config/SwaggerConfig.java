package org.example.biblioapp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// Configuracion de la documentacion de la API con OpenAPI / Swagger UI
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI biblioAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BiblioApp - API REST")
                        .version("1.0")
                        .description("Documentacion de los endpoints /api de BiblioApp (Producto 4). "
                                + "Para los endpoints securizados hay que hacer login en /api/auth/login "
                                + "y poner el token en el boton Authorize."))
                // Esquema de seguridad para enviar el token JWT como Bearer desde Swagger UI
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    // Acceso libre a Swagger UI y a la especificacion OpenAPI (sin pasar por el login web)
    @Bean
    @Order(2)
    public SecurityFilterChain swaggerFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }
}
