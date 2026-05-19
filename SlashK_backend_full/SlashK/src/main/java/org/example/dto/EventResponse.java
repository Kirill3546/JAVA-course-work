package org.example.dto;

import org.example.model.EventType;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String name,
        String description,
        LocalDateTime eventDate,
        EventType type,
        Long expositionId,
        String expositionName
) {}
