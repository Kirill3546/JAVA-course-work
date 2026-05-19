package org.example.service;

import org.example.dto.ExpositionRequest;
import org.example.dto.ExpositionResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Artifact;
import org.example.model.Category;
import org.example.model.Exposition;
import org.example.repository.ArtifactRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.ExpositionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpositionServiceTest {

    @Mock private ExpositionRepository expositionRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ArtifactRepository artifactRepository;

    @InjectMocks
    private ExpositionService expositionService;

    private Exposition buildExposition(Long id, String name, Category category) {
        return Exposition.builder()
                .id(id)
                .name(name)
                .description("Опис")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .category(category)
                .artifacts(new ArrayList<>())
                .events(new ArrayList<>())
                .build();
    }

    // ─── getAll ───────────────────────────────────────────────────

    @Test
    void getAll_ReturnsAllExpositions() {
        Exposition e1 = buildExposition(1L, "Загублена пам'ять", null);
        Exposition e2 = buildExposition(2L, "Між двох воєн", null);

        when(expositionRepository.findAll()).thenReturn(List.of(e1, e2));

        List<ExpositionResponse> result = expositionService.getAll();

        assertEquals(2, result.size());
        assertEquals("Загублена пам'ять", result.get(0).name());
    }

    @Test
    void getAll_ReturnsEmptyList_WhenNoExpositions() {
        when(expositionRepository.findAll()).thenReturn(List.of());

        List<ExpositionResponse> result = expositionService.getAll();

        assertTrue(result.isEmpty());
    }

    // ─── getById ─────────────────────────────────────────────────

    @Test
    void getById_ReturnsExposition_WhenExists() {
        Exposition exposition = buildExposition(1L, "Загублена пам'ять", null);
        when(expositionRepository.findById(1L)).thenReturn(Optional.of(exposition));

        ExpositionResponse response = expositionService.getById(1L);

        assertNotNull(response);
        assertEquals("Загублена пам'ять", response.name());
        assertNull(response.categoryName()); // без категорії
    }

    @Test
    void getById_ThrowsResourceNotFoundException_WhenNotFound() {
        when(expositionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expositionService.getById(999L));
    }

    // ─── create ─────────────────────────────────────────────────

    @Test
    void create_Success_WithoutCategoryAndArtifacts() {
        ExpositionRequest request = new ExpositionRequest(
                "Нова виставка", "Опис",
                LocalDate.of(2025, 6, 1), LocalDate.of(2025, 9, 1),
                null, null);

        Exposition saved = buildExposition(1L, "Нова виставка", null);
        when(expositionRepository.save(any(Exposition.class))).thenReturn(saved);

        ExpositionResponse response = expositionService.create(request);

        assertNotNull(response);
        assertEquals("Нова виставка", response.name());
        assertNull(response.categoryName());
        verify(categoryRepository, never()).findById(any());
    }

    @Test
    void create_Success_WithCategoryAndArtifacts() {
        Category cat = Category.builder().id(1L).name("Одяг").build();
        Artifact artifact = Artifact.builder().id(1L).title("Рушник")
                .owner(org.example.model.User.builder().id(1L).email("a@a.com").name("A").build())
                .category(cat).build();

        ExpositionRequest request = new ExpositionRequest(
                "З категорією", "Опис",
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 6, 30),
                1L, List.of(1L));

        Exposition saved = buildExposition(2L, "З категорією", cat);
        saved.setArtifacts(List.of(artifact));

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(artifactRepository.findAllById(List.of(1L))).thenReturn(List.of(artifact));
        when(expositionRepository.save(any(Exposition.class))).thenReturn(saved);

        ExpositionResponse response = expositionService.create(request);

        assertNotNull(response);
        assertEquals("Одяг", response.categoryName());
        assertEquals(1, response.artifactTitles().size());
        assertEquals("Рушник", response.artifactTitles().get(0));
    }

    @Test
    void create_ThrowsResourceNotFoundException_WhenCategoryNotFound() {
        ExpositionRequest request = new ExpositionRequest(
                "Виставка", "Опис",
                LocalDate.of(2025, 1, 1), null,
                99L, null);

        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expositionService.create(request));
        verify(expositionRepository, never()).save(any());
    }

    // ─── update ─────────────────────────────────────────────────

    @Test
    void update_Success_WhenExpositionExists() {
        Exposition existing = buildExposition(1L, "Стара назва", null);
        ExpositionRequest request = new ExpositionRequest(
                "Нова назва", "Новий опис",
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 10, 1),
                null, null);

        when(expositionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(expositionRepository.save(any(Exposition.class))).thenAnswer(inv -> inv.getArgument(0));

        ExpositionResponse response = expositionService.update(1L, request);

        assertEquals("Нова назва", response.name());
        assertEquals("Новий опис", response.description());
    }

    @Test
    void update_ThrowsResourceNotFoundException_WhenExpositionNotFound() {
        ExpositionRequest request = new ExpositionRequest(
                "Назва", "Опис", null, null, null, null);

        when(expositionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expositionService.update(999L, request));
    }

    // ─── delete ─────────────────────────────────────────────────

    @Test
    void delete_Success_WhenExpositionExists() {
        Exposition exposition = buildExposition(1L, "Виставка", null);
        when(expositionRepository.findById(1L)).thenReturn(Optional.of(exposition));

        assertDoesNotThrow(() -> expositionService.delete(1L));
        verify(expositionRepository).delete(exposition);
    }

    @Test
    void delete_ThrowsResourceNotFoundException_WhenNotFound() {
        when(expositionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expositionService.delete(404L));
        verify(expositionRepository, never()).delete(any());
    }
}
