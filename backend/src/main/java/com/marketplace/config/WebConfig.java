package com.marketplace.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private static final String DEFAULT_ALLOWED_ORIGIN = "http://localhost:5173";

    private final CorsProperties corsProperties;

    public WebConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> origins = corsProperties.getAllowedOrigins();

        String[] allowedOrigins;

        if (origins == null || origins.isEmpty())
            allowedOrigins = new String[] { DEFAULT_ALLOWED_ORIGIN };
        else
            allowedOrigins = origins.toArray(new String[0]);

        registry.addMapping("/api/**").allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "PUT", "POST", "PATCH", "DELETE", "OPTIONS").allowedHeaders("*")
                .allowedHeaders("X-Trace-Id").allowCredentials(true).maxAge(3600);
    }
}
