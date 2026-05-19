package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.EventRequest;
import org.example.model.Event;
import org.example.model.EventType;
import org.example.model.Exposition;
import org.example.repository.EventRepository;
import org.example.repository.ExpositionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EventControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired EventRepository eventRepository;
    @Autowired ExpositionRepository expositionRepository;

    private Exposition exposition;
    private Event savedEvent;

    @BeforeEach
    void setUp() {
        exposition = expositionRepository.save(
                Exposition.builder()
                        .name("Тестова Експозиція")
                        .description("Опис")
                        .startDate(LocalDate.of(2025, 1, 1))
                        .endDate(LocalDate.of(2025, 12, 31))
                        .artifacts(new ArrayList<>())
                        .events(new ArrayList<>())
                        .build());

        savedEvent = eventRepository.save(
                Event.builder()
                        .name("Відкриття")
                        .description("Урочисте відкриття")
                        .eventDate(LocalDateTime.of(2025, 3, 15, 12, 0))
                        .type(EventType.EXHIBITION)
                        .exposition(exposition)
                        .build());
    }

    // ─── GET /api/v1/events ───────────────────────────────────

    @Test
    void getAll_Returns200_WithNoFilters() throws Exception {
        mockMvc.perform(get("/api/v1/events")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Відкриття"));
    }

    @Test
    void getAll_Returns200_FilteredByExpositionId() throws Exception {
        mockMvc.perform(get("/api/v1/events")
                        .param("expositionId", String.valueOf(exposition.getId()))
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].expositionId").value(exposition.getId()));
    }

    @Test
    void getAll_Returns200_FilteredByType() throws Exception {
        mockMvc.perform(get("/api/v1/events")
                        .param("type", "EXHIBITION")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("EXHIBITION"));
    }

    @Test
    void getAll_Returns200_EmptyList_WhenFilterDoesNotMatch() throws Exception {
        mockMvc.perform(get("/api/v1/events")
                        .param("type", "EVENT")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAll_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isUnauthorized());
    }

    // ─── GET /api/v1/events/{id} ─────────────────────────────

    @Test
    void getById_Returns200_WhenExists() throws Exception {
        mockMvc.perform(get("/api/v1/events/" + savedEvent.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Відкриття"))
                .andExpect(jsonPath("$.type").value("EXHIBITION"))
                .andExpect(jsonPath("$.expositionName").value("Тестова Експозиція"));
    }

    @Test
    void getById_Returns404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/events/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/v1/events ──────────────────────────────────

    @Test
    void create_Returns201_WhenValidRequest() throws Exception {
        EventRequest request = new EventRequest(
                "Лекція про побут",
                "Публічна лекція",
                LocalDateTime.of(2025, 6, 10, 18, 0),
                EventType.EVENT,
                exposition.getId());

        mockMvc.perform(post("/api/v1/events")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Лекція про побут"))
                .andExpect(jsonPath("$.type").value("EVENT"))
                .andExpect(jsonPath("$.expositionId").value(exposition.getId()));
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        EventRequest request = new EventRequest(
                "Захід", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                EventType.EVENT, exposition.getId());

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns400_WhenNameIsBlank() throws Exception {
        EventRequest request = new EventRequest(
                "", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                EventType.EVENT, exposition.getId());

        mockMvc.perform(post("/api/v1/events")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns404_WhenExpositionNotFound() throws Exception {
        EventRequest request = new EventRequest(
                "Захід", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                EventType.EVENT, 9999L);

        mockMvc.perform(post("/api/v1/events")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /api/v1/events/{id} ───────────────────────────

    @Test
    void delete_Returns204_WhenEventExists() throws Exception {
        mockMvc.perform(delete("/api/v1/events/" + savedEvent.getId())
                        .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns404_WhenEventNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/events/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/events/" + savedEvent.getId()))
                .andExpect(status().isUnauthorized());
    }
}
