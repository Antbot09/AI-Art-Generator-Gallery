package com.example.aiart.controller;

import com.example.aiart.entity.ArtworkEntity;
import com.example.aiart.service.ArtService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ArtController {

    private final ArtService artService;

    public ArtController(ArtService artService) {
        this.artService = artService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, String> body) {
        String prompt = body.getOrDefault("prompt", "");
        String title = body.getOrDefault("title", "Untitled");
        
        if (prompt.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Prompt is required"));
        }

        try {
            byte[] imageData = artService.generateImage(prompt, title);
            if (imageData == null || imageData.length == 0) {
                return ResponseEntity.status(500).body(Map.of("error", "Failed to generate image"));
            }

            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header("Content-Length", String.valueOf(imageData.length))
                .header("Cache-Control", "no-cache")
                .header("Content-Disposition", "attachment; filename=\"generated-art.png\"")
                .body(imageData);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping(path = "/gallery/recent", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ArtworkEntity>> galleryByRecent() {
        return ResponseEntity.ok(artService.listGalleryByRecent());
    }

    @GetMapping(path = "/gallery/popular", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ArtworkEntity>> galleryByPopular() {
        return ResponseEntity.ok(artService.listGalleryByPopular());
    }

    @PostMapping(path = "/artwork/{id}/like", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArtworkEntity> likeArtwork(@PathVariable("id") String artworkId) {
        return ResponseEntity.ok(artService.likeArtwork(artworkId));
    }
}
