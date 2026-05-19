package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.ExpositionRequest;
import org.example.dto.ExpositionResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Artifact;
import org.example.model.Category;
import org.example.model.Exposition;
import org.example.repository.ArtifactRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.ExpositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpositionService {

    private final ExpositionRepository expositionRepository;
    private final CategoryRepository categoryRepository;
    private final ArtifactRepository artifactRepository;

    @Transactional(readOnly = true)
    public List<ExpositionResponse> getAll() {
        return expositionRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpositionResponse getById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    @Transactional
    public ExpositionResponse create(ExpositionRequest request) {
        Category category = resolveCategory(request.categoryId());

        List<Artifact> artifacts = request.artifactIds() != null
                ? artifactRepository.findAllById(request.artifactIds())
                : List.of();

        Exposition exposition = Exposition.builder()
                .name(request.name())
                .description(request.description())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .category(category)
                .artifacts(artifacts)
                .build();

        return mapToResponse(expositionRepository.save(exposition));
    }

    @Transactional
    public ExpositionResponse update(Long id, ExpositionRequest request) {
        Exposition exposition = findOrThrow(id);

        exposition.setName(request.name());
        exposition.setDescription(request.description());
        exposition.setStartDate(request.startDate());
        exposition.setEndDate(request.endDate());
        exposition.setCategory(resolveCategory(request.categoryId()));

        if (request.artifactIds() != null) {
            exposition.setArtifacts(artifactRepository.findAllById(request.artifactIds()));
        }

        return mapToResponse(expositionRepository.save(exposition));
    }

    @Transactional
    public void delete(Long id) {
        expositionRepository.delete(findOrThrow(id));
    }

    // ---- helpers ----

    private Exposition findOrThrow(Long id) {
        return expositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exposition not found"));
    }

    /** Категорія необов'язкова: якщо categoryId == null, повертаємо null */
    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private ExpositionResponse mapToResponse(Exposition e) {
        return new ExpositionResponse(
                e.getId(),
                e.getName(),
                e.getDescription(),
                e.getStartDate(),
                e.getEndDate(),
                e.getCategory() != null ? e.getCategory().getName() : null,
                e.getArtifacts().stream().map(Artifact::getTitle).toList()
        );
    }
}
