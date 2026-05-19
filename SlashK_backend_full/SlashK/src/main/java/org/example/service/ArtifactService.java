package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.ArtifactRequest;
import org.example.dto.ArtifactResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Artifact;
import org.example.model.Category;
import org.example.model.User;
import org.example.repository.ArtifactRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtifactService {

    private final ArtifactRepository artifactRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ArtifactResponse> getAllArtifacts(Integer year) {
        return artifactRepository.findByFilters(year).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ArtifactResponse createArtifact(ArtifactRequest request, String userEmail, String userName) {
        // Якщо користувач логіниться вперше - створюємо його в базі
        User owner = userRepository.findByEmail(userEmail)
                .orElseGet(() -> userRepository.save(User.builder()
                        .email(userEmail)
                        .name(userName)
                        .build()));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Artifact artifact = Artifact.builder()
                .title(request.title())
                .description(request.description())
                .photoUrl(request.photoUrl())
                .creationYear(request.creationYear())
                .location(request.location())
                .owner(owner)
                .category(category)
                .build();

        return mapToResponse(artifactRepository.save(artifact));
    }

    @Transactional
    public void deleteArtifact(Long artifactId, String userEmail) {
        Artifact artifact = artifactRepository.findById(artifactId)
                .orElseThrow(() -> new ResourceNotFoundException("Artifact not found"));

        if (!artifact.getOwner().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You can only delete your own artifacts");
        }

        artifactRepository.delete(artifact);
    }

    // Ручний маппер. Для великих проектів краще юзати MapStruct.
    private ArtifactResponse mapToResponse(Artifact artifact) {
        return new ArtifactResponse(
                artifact.getId(),
                artifact.getTitle(),
                artifact.getDescription(),
                artifact.getPhotoUrl(),
                artifact.getCreationYear(),
                artifact.getLocation(),
                artifact.getCategory() != null ? artifact.getCategory().getName() : null,
                artifact.getOwner().getName()
        );
    }
}