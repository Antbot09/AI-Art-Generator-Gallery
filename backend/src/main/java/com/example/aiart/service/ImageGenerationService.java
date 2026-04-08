package com.example.aiart.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import java.util.Optional;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import reactor.netty.http.client.HttpClient;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class ImageGenerationService {

    @Value("${deepai.api.key}")
    private String deepaiApiKey;

    private static final String DEEPAI_API_URL = "https://api.deepai.org/api/text2img";

    private WebClient webClient;
    private final FileStorageService fileStorageService;
    
    @Value("${dev.trustAllSsl:false}")
    private boolean trustAllSsl;

    public ImageGenerationService(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }
    
    private void logRequest(String prompt) {
        System.out.println("==== DeepAI API Request Details ====");
        System.out.println("API URL: " + DEEPAI_API_URL);
        System.out.println("API Key: " + (deepaiApiKey != null ? (deepaiApiKey.substring(0, 5) + "...") : "null"));
        System.out.println("Prompt: " + prompt);
        System.out.println("=====================================");
    }
    
    private static class DeepAIResponse {
        @JsonProperty("output_url")
        public String output_url;
    }

    @PostConstruct
    public void initWebClient() {
        System.out.println("Initializing WebClient for DeepAI API");
        if (deepaiApiKey == null || deepaiApiKey.isBlank()) {
            System.err.println("WARNING: DeepAI API key is not configured properly!");
        }

        HttpClient httpClient = HttpClient.create()
            .followRedirect(true);

        if (this.trustAllSsl) {
            try {
                httpClient = httpClient.secure(t -> {
                    try {
                        t.sslContext(
                            SslContextBuilder.forClient()
                                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                                .build()
                        );
                    } catch (javax.net.ssl.SSLException e) {
                        throw new RuntimeException("Failed to build SSL context", e);
                    }
                });
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize trust-all SSL context", e);
            }
        }

        this.webClient = WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .build();
    }

    private byte[] generateImageWithDeepAI(String prompt) {
        try {
            System.out.println("Calling DeepAI API with prompt: " + prompt);
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("text", prompt);
            
            DeepAIResponse response = webClient
                .post()
                .uri(DEEPAI_API_URL)
                .header("api-key", deepaiApiKey)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(formData)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), error -> 
                    reactor.core.publisher.Mono.error(new RuntimeException("DeepAI Client error: " + error.statusCode())))
                .onStatus(status -> status.is5xxServerError(), error -> 
                    reactor.core.publisher.Mono.error(new RuntimeException("DeepAI Server error: " + error.statusCode())))
                .bodyToMono(DeepAIResponse.class)
                .block();

            if (response != null && response.output_url != null) {
                System.out.println("DeepAI returned image URL: " + response.output_url);
                
                // Download the image from the URL
                byte[] imageData = webClient
                    .get()
                    .uri(response.output_url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();
                    
                if (imageData != null && imageData.length > 0) {
                    System.out.println("Successfully downloaded image: " + imageData.length + " bytes");
                    return imageData;
                }
            }
            throw new RuntimeException("No valid response received from DeepAI API");
        } catch (Exception e) {
            System.err.println("Error in generateImageWithDeepAI: " + e.getMessage());
            throw new RuntimeException("Failed to generate image: " + e.getMessage(), e);
        }
    }

    public Optional<byte[]> generateImage(String prompt) {
        logRequest(prompt);
        
        if (deepaiApiKey == null || deepaiApiKey.isBlank()) {
            System.err.println("ERROR: DeepAI API key not configured");
            return Optional.empty();
        }

        try {
            System.out.println("Sending request to DeepAI API...");
            
            byte[] generatedImage = generateImageWithDeepAI(prompt);

            if (generatedImage != null && generatedImage.length > 0) {
                String fileName = fileStorageService.storeFile(generatedImage, "png");
                System.out.println("Successfully stored generated image as: " + fileName);
                return Optional.of(generatedImage);
            } else {
                System.err.println("Downloaded image was null or empty");
                return Optional.empty();
            }
        } catch (Exception e) {
            System.err.println("=== Error Generating Image ===");
            System.err.println("Error message: " + e.getMessage());
            System.err.println("Stack trace:");
            e.printStackTrace();
            return Optional.empty();
        }
    }
}