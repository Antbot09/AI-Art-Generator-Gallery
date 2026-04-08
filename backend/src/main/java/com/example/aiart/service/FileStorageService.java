package com.example.aiart.service;

import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
// ...existing code...

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {
    
    private final Path uploadLocation;

    public FileStorageService() {
        this.uploadLocation = Paths.get("uploads").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }

    public String storeFile(byte[] fileData, String fileExtension) {
        try {
            String fileName = UUID.randomUUID().toString() + "." + fileExtension;
            Path targetLocation = this.uploadLocation.resolve(fileName);
            
            // Ensure uploads directory exists
            Files.createDirectories(this.uploadLocation);
            
            // Write file with proper permissions
            Files.write(targetLocation, fileData);
            
            // Set file permissions to allow reading by all
            try {
                Files.setPosixFilePermissions(targetLocation, 
                    java.util.Set.of(
                        java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                        java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
                        java.nio.file.attribute.PosixFilePermission.GROUP_READ,
                        java.nio.file.attribute.PosixFilePermission.OTHERS_READ
                    )
                );
            } catch (UnsupportedOperationException e) {
                // Windows doesn't support POSIX permissions, ignore
            }
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not store the file.", e);
        }
    }

    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.uploadLocation.resolve(fileName).normalize();
            
            // Security check - prevent directory traversal
            if (!filePath.startsWith(this.uploadLocation.normalize())) {
                throw new RuntimeException("Invalid file path: " + fileName);
            }
            
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("File not found or not readable: " + fileName);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid file URL: " + fileName, e);
        }
    }
}