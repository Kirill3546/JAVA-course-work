package org.example.service;

import org.example.dto.EventRequest;
import org.example.dto.EventResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Event;
import org.example.model.EventType;
import org.example.model.Exposition;
import org.example.repository.EventRepository;
import org.example.repository.ExpositionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock private EventRepository eventRepository;
    @Mock private ExpositionRepository expositionRepository;

    @InjectMocks
    private EventService eventService;

    private Exposition buildExposition(Long id) {
        return Exposition.builder()
                .id(id)
                .name("Тестова експозиція")
                .description("Опис")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .artifacts(new ArrayList<>())
                .events(new ArrayList<>())
                .build();
    }

    private Event buildEvent(Long id, EventType type, Exposition exposition) {
        return Event.builder()
                .id(id)
                .name("Тестовий івент")
                .description("Опис")
                .eventDate(LocalDateTime.of(2025, 3, 15, 10, 0))
                .type(type)
                .exposition(exposition)
                .build();
    }

    // ─── getAll ───────────────────────────────────────────────────

    @Test
    void getAll_ReturnsAllEvents_WhenNoFilters() {
        Exposition expo = buildExposition(1L);
        Event e1 = buildEvent(1L, EventType.EVENT, expo);
        Event e2 = buildEvent(2L, EventType.EXHIBITION, expo);

        when(eventRepository.findAll()).thenReturn(List.of(e1, e2));

        List<EventResponse> result = eventService.getAll(null, null);

        assertEquals(2, result.size());
        verify(eventRepository).findAll();
        verify(eventRepository, never()).findByExpositionId(any());
    }

    @Test
    void getAll_FiltersByExpositionId_WhenOnlyExpositionIdProvided() {
        Exposition expo = buildExposition(1L);
        Event e = buildEvent(1L, EventType.EVENT, expo);

        when(eventRepository.findByExpositionId(1L)).thenReturn(List.of(e));

        List<EventResponse> result = eventService.getAll(1L, null);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).expositionId());
        verify(eventRepository).findByExpositionId(1L);
    }

    @Test
    void getAll_FiltersByType_WhenOnlyTypeProvided() {
        Exposition expo = buildExposition(1L);
        Event e = buildEvent(1L, EventType.EXHIBITION, expo);

        when(eventRepository.findByType(EventType.EXHIBITION)).thenReturn(List.of(e));

        List<EventResponse> result = eventService.getAll(null, EventType.EXHIBITION);

        assertEquals(1, result.size());
        assertEquals(EventType.EXHIBITION, result.get(0).type());
    }

    @Test
    void getAll_FiltersByExpositionIdAndType_WhenBothProvided() {
        Exposition expo = buildExposition(1L);
        Event e = buildEvent(1L, EventType.EVENT, expo);

        when(eventRepository.findByExpositionIdAndType(1L, EventType.EVENT)).thenReturn(List.of(e));

        List<EventResponse> result = eventService.getAll(1L, EventType.EVENT);

        assertEquals(1, result.size());
        verify(eventRepository).findByExpositionIdAndType(1L, EventType.EVENT);
    }

    // ─── getById ─────────────────────────────────────────────────

    @Test
    void getById_ReturnsEvent_WhenExists() {
        Exposition expo = buildExposition(1L);
        Event e = buildEvent(5L, EventType.EVENT, expo);

        when(eventRepository.findById(5L)).thenReturn(Optional.of(e));

        EventResponse response = eventService.getById(5L);

        assertNotNull(response);
        assertEquals(5L, response.id());
        assertEquals("Тестовий івент", response.name());
    }

    @Test
    void getById_ThrowsResourceNotFoundException_WhenNotFound() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> eventService.getById(999L));
    }

    // ─── create ─────────────────────────────────────────────────

    @Test
    void create_Success_WhenExpositionExists() {
        Exposition expo = buildExposition(1L);
        EventRequest request = new EventRequest(
                "Відкриття", "Урочисте відкриття",
                LocalDateTime.of(2025, 5, 1, 12, 0),
                EventType.EXHIBITION, 1L);

        when(expositionRepository.findById(1L)).thenReturn(Optional.of(expo));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> {
            Event saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        EventResponse response = eventService.create(request);

        assertNotNull(response);
        assertEquals("Відкриття", response.name());
        assertEquals(EventType.EXHIBITION, response.type());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void create_ThrowsResourceNotFoundException_WhenExpositionNotFound() {
        EventRequest request = new EventRequest(
                "Захід", "Опис",
                LocalDateTime.of(2025, 6, 1, 10, 0),
                EventType.EVENT, 99L);

        when(expositionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> eventService.create(request));
        verify(eventRepository, never()).save(any());
    }

    // ─── delete ─────────────────────────────────────────────────

    @Test
    void delete_Success_WhenEventExists() {
        Exposition expo = buildExposition(1L);
        Event e = buildEvent(3L, EventType.EVENT, expo);

        when(eventRepository.findById(3L)).thenReturn(Optional.of(e));

        assertDoesNotThrow(() -> eventService.delete(3L));
        verify(eventRepository).delete(e);
    }

    @Test
    void delete_ThrowsResourceNotFoundException_WhenEventNotFound() {
        when(eventRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> eventService.delete(404L));
        verify(eventRepository, never()).delete(any());
    }
}
