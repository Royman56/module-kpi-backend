package com.sixbell.monitoring.modulekpi.api.infrastructure.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addResponses("200", new ApiResponse().description("Operación exitosa"))
                        .addResponses("400", new ApiResponse().description("Solicitud incorrecta"))
                        .addResponses("404", new ApiResponse().description("No encontrado"))
                        .addResponses("500", new ApiResponse().description("Error interno del servidor"))
                );
    }
}
