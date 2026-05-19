package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.model.EventType;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String name,
        String description,
        @NotNull LocalDateTime eventDate,
        @NotNull EventType type,          // EXHIBITION або EVENT
        @NotNull Long expositionId
) {}
