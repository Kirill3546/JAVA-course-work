package org.example.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

public record ExpositionRequest(
        @NotBlank String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        Long categoryId,        // необов'язкова категорія
        List<Long> artifactIds  // артефакти що входять до експозиції
) {}
