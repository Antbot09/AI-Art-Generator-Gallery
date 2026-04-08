package com.example.aiart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {
    
    @Value("${upload.dir:uploads}")
    private String uploadsDir;

    @Bean
    public FileSystemResource uploadDirectory() {
        try {
            Path uploadPath = Paths.get(uploadsDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            System.out.println("Initialized upload directory at: " + uploadPath);
            return new FileSystemResource(uploadPath.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize upload directory", e);
        }
    }
}