package org.example.dto;

import java.time.LocalDate;
import java.util.List;

public record ExpositionResponse(
        Long id,
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        String categoryName,        // null якщо без категорії
        List<String> artifactTitles
) {}
