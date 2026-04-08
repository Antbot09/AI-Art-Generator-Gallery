package com.example.aiart.model;

import java.time.Instant;

public class ArtImage {
    private String id;
    private String filename;
    private String url;
    private String prompt;
    private Instant createdAt;

    public ArtImage() {}

    public ArtImage(String id, String filename, String url, String prompt, Instant createdAt) {
        this.id = id;
        this.filename = filename;
        this.url = url;
        this.prompt = prompt;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
