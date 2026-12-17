package com.marketplace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI marketplaceOpenAPI() {
        return new OpenAPI().info(new Info().title("C2C Marketplace API").description(
                "REST API for C2C second-hand marketplace. " + "Phase 0 only exposes platform health endpoints.")
                .version("v1.0.0"));
    }
}
