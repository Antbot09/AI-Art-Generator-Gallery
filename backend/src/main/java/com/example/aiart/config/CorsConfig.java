package com.example.aiart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // Allow frontend URL
        config.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        
        // Allow all headers and methods
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Allow cookies and authorization headers
        config.setAllowCredentials(true);
        
        // Add exposed headers if needed
        config.setExposedHeaders(Arrays.asList("Content-Disposition", "X-Auth-Token"));
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}