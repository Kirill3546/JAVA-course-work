package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.EventRequest;
import org.example.dto.EventResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Event;
import org.example.model.EventType;
import org.example.model.Exposition;
import org.example.repository.EventRepository;
import org.example.repository.ExpositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final ExpositionRepository expositionRepository;

    @Transactional(readOnly = true)
    public List<EventResponse> getAll(Long expositionId, EventType type) {
        List<Event> events;

        if (expositionId != null && type != null) {
            events = eventRepository.findByExpositionIdAndType(expositionId, type);
        } else if (expositionId != null) {
            events = eventRepository.findByExpositionId(expositionId);
        } else if (type != null) {
            events = eventRepository.findByType(type);
        } else {
            events = eventRepository.findAll();
        }

        return events.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    @Transactional
    public EventResponse create(EventRequest request) {
        Exposition exposition = expositionRepository.findById(request.expositionId())
                .orElseThrow(() -> new ResourceNotFoundException("Exposition not found"));

        Event event = Event.builder()
                .name(request.name())
                .description(request.description())
                .eventDate(request.eventDate())
                .type(request.type())
                .exposition(exposition)
                .build();

        return mapToResponse(eventRepository.save(event));
    }

    @Transactional
    public void delete(Long id) {
        eventRepository.delete(findOrThrow(id));
    }

    // ---- helpers ----

    private Event findOrThrow(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private EventResponse mapToResponse(Event e) {
        return new EventResponse(
                e.getId(),
                e.getName(),
                e.getDescription(),
                e.getEventDate(),
                e.getType(),
                e.getExposition().getId(),
                e.getExposition().getName()
        );
    }
}
