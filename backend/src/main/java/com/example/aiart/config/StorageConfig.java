package com.example.aiart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class StorageConfig {

    @Value("${upload.dir:uploads}")
    private String uploadsDir;

    @Bean
    CommandLineRunner init() {
        return args -> {
            Path uploadPath = Paths.get(uploadsDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            System.out.println("Created uploads directory at: " + uploadPath.toString());
        };
    }
}