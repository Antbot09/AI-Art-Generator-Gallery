package com.example.aiart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.dir:uploads}")
    private String uploadsDir;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("*")
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadsDir).toAbsolutePath().normalize();
        String uploadAbsolutePath = uploadPath.toString().replace('\\', '/');
        
        // Create uploads directory if it doesn't exist
        try {
            java.nio.file.Files.createDirectories(uploadPath);
            System.out.println("Created uploads directory at: " + uploadPath);
        } catch (Exception e) {
            throw new RuntimeException("Could not create upload directory: " + uploadPath, e);
        }

        // Configure resource handler for uploads directory
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadAbsolutePath + "/")
                .setCachePeriod(0)
                .resourceChain(false);

        System.out.println("Configured resource handler for uploads at: /uploads/**");
    }
}
