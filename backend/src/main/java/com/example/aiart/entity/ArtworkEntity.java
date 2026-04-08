package com.example.aiart.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "artworks")
@Data
public class ArtworkEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String prompt;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private Instant createdAt;

    @Column
    private String createdBy;

    @Column
    private Integer likes = 0;

    @Column(length = 1000)
    private String description;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}