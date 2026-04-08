package com.example.aiart.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import java.util.Optional;

@Service
public class ArtGenerationService {

    @Value("${deepai.api.key:}")
    private String apiKey;

    private static final String DEEPAI_API_URL = "https://api.deepai.org/api/text2img";
    private final WebClient webClient;
    private final FileStorageService fileStorageService;

    public ArtGenerationService(WebClient.Builder webClientBuilder, FileStorageService fileStorageService) {
        this.webClient = webClientBuilder.baseUrl(DEEPAI_API_URL)
            .defaultHeader("api-key", apiKey)
            .build();
        this.fileStorageService = fileStorageService;
    }

    /**
     * Generates an image from a text prompt using DeepAI's text2img API
     * @param prompt The text description of the image to generate
     * @return Optional containing the generated image data if successful
     */
    public Optional<byte[]> generateImage(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("DeepAI API key not configured");
            return Optional.empty();
        }

        try {
            // Make API call to DeepAI
            String imageUrl = webClient.post()
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue("text=" + prompt)
                .retrieve()
                .bodyToMono(DeepAIResponse.class)
                .map(response -> response.output_url)
                .block();

            if (imageUrl != null) {
                // Download the generated image
                byte[] imageData = WebClient.create()
                    .get()
                    .uri(imageUrl)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

                if (imageData != null) {
                    // Store the image and return it
                    fileStorageService.storeFile(imageData, "png");
                    return Optional.of(imageData);
                }
            }

            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Error generating image: " + e.getMessage());
            return Optional.empty();
        }
    }

    private static class DeepAIResponse {
        public String output_url;
    }
}