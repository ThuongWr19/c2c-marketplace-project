package com.marketplace.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds custom CORS properties from application.properties.
 *
 * Example:
 * app.cors.allowed-origins=http://localhost:5173
 *
 * Multiple origins:
 * app.cors.allowed-origins=http://localhost:5173,http://localhost:3000
 */
@ConfigurationProperties(prefix = "app.cors")
public class CorsProperties {
    private List<String> allowedOrigins = new ArrayList<>();
    
    public List<String> getAllowedOrigins(){
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins){
        this.allowedOrigins = allowedOrigins;
    }
}
