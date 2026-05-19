package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ArtifactRequest(
        @NotBlank String title,
        String description,
        String photoUrl,
        Integer creationYear,
        String location,
        @NotNull Long categoryId
) {}