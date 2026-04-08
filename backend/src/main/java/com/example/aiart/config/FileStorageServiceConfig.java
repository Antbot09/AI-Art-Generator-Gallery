package com.example.aiart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageServiceConfig {
    
    @Value("${upload.dir:uploads}")
    private String uploadsDir;
    
    @Bean
    public Path uploadPath() {
        Path path = Paths.get(uploadsDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(path);
            System.out.println("Initialized upload directory at: " + path);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory: " + path, e);
        }
        return path;
    }
}