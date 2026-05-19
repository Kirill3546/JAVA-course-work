package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.ExpositionRequest;
import org.example.model.Category;
import org.example.model.Exposition;
import org.example.repository.CategoryRepository;
import org.example.repository.ExpositionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExpositionControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ExpositionRepository expositionRepository;
    @Autowired CategoryRepository categoryRepository;

    private Category category;
    private Exposition savedExposition;

    @BeforeEach
    void setUp() {
        category = categoryRepository.save(
                Category.builder().name("Тест-категорія").build());

        savedExposition = expositionRepository.save(
                Exposition.builder()
                        .name("Загублена пам'ять")
                        .description("Артефакти ХХ ст.")
                        .startDate(LocalDate.of(2025, 1, 1))
                        .endDate(LocalDate.of(2025, 6, 30))
                        .artifacts(new ArrayList<>())
                        .events(new ArrayList<>())
                        .build());
    }

    // ─── GET /api/v1/expositions ──────────────────────────────

    @Test
    void getAll_Returns200_WithExpositions() throws Exception {
        mockMvc.perform(get("/api/v1/expositions")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Загублена пам'ять"));
    }

    @Test
    void getAll_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/expositions"))
                .andExpect(status().isUnauthorized());
    }

    // ─── GET /api/v1/expositions/{id} ─────────────────────────

    @Test
    void getById_Returns200_WhenExists() throws Exception {
        mockMvc.perform(get("/api/v1/expositions/" + savedExposition.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Загублена пам'ять"))
                .andExpect(jsonPath("$.description").value("Артефакти ХХ ст."));
    }

    @Test
    void getById_Returns404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/expositions/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/v1/expositions ─────────────────────────────

    @Test
    void create_Returns201_WithoutCategory() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Між двох воєн", "1918–1939",
                LocalDate.of(2025, 3, 1), null,
                null, null);

        mockMvc.perform(post("/api/v1/expositions")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Між двох воєн"))
                .andExpect(jsonPath("$.categoryName").isEmpty());
    }

    @Test
    void create_Returns201_WithCategory() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "З категорією", "Опис",
                LocalDate.of(2025, 5, 1), LocalDate.of(2025, 8, 31),
                category.getId(), null);

        mockMvc.perform(post("/api/v1/expositions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryName").value("Тест-категорія"));
    }

    @Test
    void create_Returns400_WhenNameIsBlank() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "", "Опис", null, null, null, null);

        mockMvc.perform(post("/api/v1/expositions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Виставка", "Опис", null, null, null, null);

        mockMvc.perform(post("/api/v1/expositions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns404_WhenCategoryNotFound() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Виставка", "Опис", null, null, 9999L, null);

        mockMvc.perform(post("/api/v1/expositions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── PUT /api/v1/expositions/{id} ─────────────────────────

    @Test
    void update_Returns200_WhenExpositionExists() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Оновлена назва", "Новий опис",
                LocalDate.of(2025, 4, 1), LocalDate.of(2025, 9, 1),
                null, null);

        mockMvc.perform(put("/api/v1/expositions/" + savedExposition.getId())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Оновлена назва"));
    }

    @Test
    void update_Returns404_WhenExpositionNotFound() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Назва", "Опис", null, null, null, null);

        mockMvc.perform(put("/api/v1/expositions/99999")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_Returns401_WhenNotAuthenticated() throws Exception {
        ExpositionRequest request = new ExpositionRequest(
                "Назва", "Опис", null, null, null, null);

        mockMvc.perform(put("/api/v1/expositions/" + savedExposition.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ─── DELETE /api/v1/expositions/{id} ──────────────────────

    @Test
    void delete_Returns204_WhenExpositionExists() throws Exception {
        mockMvc.perform(delete("/api/v1/expositions/" + savedExposition.getId())
                        .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns404_WhenExpositionNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/expositions/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/expositions/" + savedExposition.getId()))
                .andExpect(status().isUnauthorized());
    }
}
