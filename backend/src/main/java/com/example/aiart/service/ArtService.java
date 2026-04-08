package com.example.aiart.service;

import com.example.aiart.entity.ArtworkEntity;
import com.example.aiart.repository.ArtworkRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
// ...existing code...
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ArtService {

    @Value("${upload.dir:uploads}")
    private String uploadsDir;

    private final ImageGenerationService imageGenerationService;
    private final ArtworkRepository artworkRepository;

    public ArtService(ImageGenerationService imageGenerationService, ArtworkRepository artworkRepository) {
        this.imageGenerationService = imageGenerationService;
        this.artworkRepository = artworkRepository;
    }

    public byte[] generateImage(String prompt, String title) throws IOException {
        System.out.println("\n=== Art Generation Request ===");
        System.out.println("Title: " + title);
        System.out.println("Prompt: " + prompt);
        
        byte[] imageData = null;
        String filename = null;
        
        // Try to generate image using AI service
        Optional<byte[]> generatedImage = imageGenerationService.generateImage(prompt);
        if (!generatedImage.isEmpty()) {
            System.out.println("Successfully received AI-generated image!");
            imageData = generatedImage.get();
        } else {
            // If AI fails, create a mock image
            System.out.println("\n=== WARNING: Falling back to mock image ===");
            System.out.println("AI image generation failed or returned empty. Creating placeholder image.");
            imageData = createMockImage(prompt, title);
        }
        
        // Save artwork to database
        try {
            filename = UUID.randomUUID().toString() + ".png";
            File uploadDir = new File(uploadsDir);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // Save file to disk
            File imageFile = new File(uploadDir, filename);
            java.nio.file.Files.write(imageFile.toPath(), imageData);
            
            // Save metadata to database
            ArtworkEntity artwork = new ArtworkEntity();
            artwork.setId(UUID.randomUUID().toString());
            artwork.setTitle(title);
            artwork.setPrompt(prompt);
            artwork.setFilename(filename);
            artwork.setImageUrl("/uploads/" + filename);
            artwork.setLikes(0);
            artwork.setCreatedAt(java.time.Instant.now());
            
            artworkRepository.save(artwork);
            System.out.println("Saved artwork to database with ID: " + artwork.getId());
            
        } catch (Exception e) {
            System.err.println("Error saving artwork: " + e.getMessage());
            // Continue anyway, just return the image data
        }
        
        return imageData;
    }
    
    private byte[] createMockImage(String prompt, String title) throws IOException {
        int width = 800;
        int height = 600;
        
        // Create image with correct color model
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        
        // Enable high quality rendering
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        
        // Draw gradient background
        GradientPaint gradient = new GradientPaint(0, 0, new Color(240, 240, 255), width, height, new Color(220, 220, 235));
        g.setPaint(gradient);
        g.fillRect(0, 0, width, height);
        
        // Draw title
        g.setColor(new Color(50, 50, 50));
        g.setFont(new Font("Arial", Font.BOLD, 32));
        FontMetrics titleMetrics = g.getFontMetrics();
        int titleWidth = titleMetrics.stringWidth(title);
        g.drawString(title, (width - titleWidth) / 2, 100);
        
        // Draw prompt text with shadow
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        FontMetrics metrics = g.getFontMetrics();
        int y = 200;
        
        for (String line : wrapText(prompt, 40)) {
            int lineWidth = metrics.stringWidth(line);
            int x = (width - lineWidth) / 2;
            
            // Draw text shadow
            g.setColor(new Color(0, 0, 0, 50));
            g.drawString(line, x + 2, y + 2);
            
            // Draw main text
            g.setColor(new Color(50, 50, 50));
            g.drawString(line, x, y);
            
            y += 40;
        }
        
        // Draw decorative border
        int margin = 20;
        g.setColor(new Color(100, 100, 100, 100));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(margin, margin, width - 2*margin, height - 2*margin, 20, 20);
        
        g.dispose();
        
        // Convert BufferedImage to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            boolean written = ImageIO.write(img, "PNG", baos);
            if (!written) {
                throw new IOException("Failed to write image as PNG");
            }
            
            baos.flush();
            byte[] imageData = baos.toByteArray();
            
            if (imageData.length == 0) {
                throw new IOException("Generated empty image data");
            }
            
            return imageData;
        } finally {
            try {
                baos.close();
            } catch (IOException e) {
                // Ignore close errors
            }
        }
    }

    public List<ArtworkEntity> listGalleryByRecent() {
        return artworkRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<ArtworkEntity> listGalleryByPopular() {
        return artworkRepository.findAllByOrderByLikesDesc();
    }

    @Transactional
    public ArtworkEntity likeArtwork(String artworkId) {
        ArtworkEntity artwork = artworkRepository.findById(artworkId)
            .orElseThrow(() -> new RuntimeException("Artwork not found"));
        artwork.setLikes(artwork.getLikes() + 1);
        return artworkRepository.save(artwork);
    }    private List<String> wrapText(String text, int maxChars) {
        List<String> lines = new java.util.ArrayList<>();
        String[] parts = text.split(" ");
        StringBuilder cur = new StringBuilder();
        for (String p : parts) {
            if (cur.length() + p.length() + 1 > maxChars) {
                lines.add(cur.toString());
                cur = new StringBuilder();
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(p);
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }
}
