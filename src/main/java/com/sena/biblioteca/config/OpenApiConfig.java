package com.sena.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos que se muestran en Swagger UI. */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI bibliotecaOpenApi() {
        return new OpenAPI().info(new Info()
            .title("Sistema de Gestión de Biblioteca")
            .description("API REST para administrar libros, lectores, administradores y préstamos.")
            .version("1.0.0"));
    }
}
