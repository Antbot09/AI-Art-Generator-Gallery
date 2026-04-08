package com.example.aiart.repository;

import com.example.aiart.entity.ArtworkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArtworkRepository extends JpaRepository<ArtworkEntity, String> {
    List<ArtworkEntity> findAllByOrderByCreatedAtDesc();
    List<ArtworkEntity> findAllByOrderByLikesDesc();
}