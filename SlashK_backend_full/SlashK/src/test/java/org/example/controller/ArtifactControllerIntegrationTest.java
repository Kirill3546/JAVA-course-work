package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.ArtifactRequest;
import org.example.model.Artifact;
import org.example.model.Category;
import org.example.model.User;
import org.example.repository.ArtifactRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.UserRepository;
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

import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ArtifactControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ArtifactRepository artifactRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired UserRepository userRepository;

    private Category category;
    private User owner;

    @BeforeEach
    void setUp() {
        category = categoryRepository.save(
                Category.builder().name("Тест-категорія").build());
        owner = userRepository.save(
                User.builder().email("owner@test.com").name("Test Owner").build());
    }

    // ─── GET /api/v1/artifacts — публічний доступ ─────────────

    @Test
    void getAll_ReturnsEmptyList_WhenNoArtifacts() throws Exception {
        mockMvc.perform(get("/api/v1/artifacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getAll_ReturnsArtifacts_WithYearFilter() throws Exception {
        artifactRepository.save(Artifact.builder()
                .title("Рушник").description("Опис").creationYear(1920)
                .location("Київ").owner(owner).category(category).build());

        mockMvc.perform(get("/api/v1/artifacts").param("year", "1920"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Рушник"))
                .andExpect(jsonPath("$[0].creationYear").value(1920));
    }

    @Test
    void getAll_ReturnsEmptyList_WhenYearDoesNotMatch() throws Exception {
        artifactRepository.save(Artifact.builder()
                .title("Рушник").description("Опис").creationYear(1920)
                .location("Київ").owner(owner).category(category).build());

        mockMvc.perform(get("/api/v1/artifacts").param("year", "1800"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // ─── POST /api/v1/artifacts ───────────────────────────────

    @Test
    void create_Returns201_WhenValidRequest() throws Exception {
        ArtifactRequest request = new ArtifactRequest(
                "Глечик", "Керамічний глечик", "http://img.url", 1905, "Полтава",
                category.getId());

        mockMvc.perform(post("/api/v1/artifacts")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))
                                .authorities(new SimpleGrantedAuthority("SCOPE_read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Глечик"))
                .andExpect(jsonPath("$.categoryName").value("Тест-категорія"))
                .andExpect(jsonPath("$.ownerName").value("Test Owner"));
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        ArtifactRequest request = new ArtifactRequest(
                "Глечик", "Опис", "url", 1905, "Полтава", category.getId());

        mockMvc.perform(post("/api/v1/artifacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns400_WhenTitleIsBlank() throws Exception {
        ArtifactRequest request = new ArtifactRequest(
                "", "Опис", "url", 1905, "Полтава", category.getId());

        mockMvc.perform(post("/api/v1/artifacts")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner")))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns404_WhenCategoryNotFound() throws Exception {
        ArtifactRequest request = new ArtifactRequest(
                "Глечик", "Опис", "url", 1905, "Полтава", 9999L);

        mockMvc.perform(post("/api/v1/artifacts")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner")))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /api/v1/artifacts/{id} ────────────────────────

    @Test
    void delete_Returns204_WhenOwnerDeletes() throws Exception {
        Artifact artifact = artifactRepository.save(Artifact.builder()
                .title("Рушник").description("Опис").creationYear(1920)
                .location("Київ").owner(owner).category(category).build());

        mockMvc.perform(delete("/api/v1/artifacts/" + artifact.getId())
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns403_WhenNotOwner() throws Exception {
        Artifact artifact = artifactRepository.save(Artifact.builder()
                .title("Рушник").description("Опис").creationYear(1920)
                .location("Київ").owner(owner).category(category).build());

        mockMvc.perform(delete("/api/v1/artifacts/" + artifact.getId())
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "other@test.com", "name", "Other User"))))))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_Returns404_WhenArtifactNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/artifacts/99999")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/artifacts/1"))
                .andExpect(status().isUnauthorized());
    }
}
