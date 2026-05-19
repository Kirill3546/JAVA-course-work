package org.example.dto;

public record ArtifactResponse(
        Long id,
        String title,
        String description,
        String photoUrl,
        Integer creationYear,
        String location,
        String categoryName,
        String ownerName
) {}