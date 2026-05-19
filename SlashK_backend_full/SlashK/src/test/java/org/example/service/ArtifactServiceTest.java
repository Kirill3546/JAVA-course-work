package org.example.service;

import org.example.dto.ArtifactRequest;
import org.example.dto.ArtifactResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Artifact;
import org.example.model.Category;
import org.example.model.User;
import org.example.repository.ArtifactRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtifactServiceTest {

    @Mock private ArtifactRepository artifactRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private ArtifactService artifactService;

    // getAllArtifacts

    @Test
    void getAllArtifacts_ReturnsEmptyList_WhenNoArtifacts() {
        when(artifactRepository.findByFilters(null)).thenReturn(List.of());
        List<ArtifactResponse> result = artifactService.getAllArtifacts(null);
        assertTrue(result.isEmpty());
        verify(artifactRepository).findByFilters(null);
    }

    @Test
    void getAllArtifacts_FiltersByYear_WhenYearProvided() {
        User user = User.builder().id(1L).email("a@a.com").name("A").build();
        Category cat = Category.builder().id(1L).name("Одяг").build();
        Artifact artifact = Artifact.builder()
                .id(1L).title("Рушник").description("Опис")
                .photoUrl("url").creationYear(1920).location("Київ")
                .owner(user).category(cat).build();
        when(artifactRepository.findByFilters(1920)).thenReturn(List.of(artifact));
        List<ArtifactResponse> result = artifactService.getAllArtifacts(1920);
        assertEquals(1, result.size());
        assertEquals(1920, result.get(0).creationYear());
    }

    // createArtifact — позитивні

    @Test
    void createArtifact_Success_WhenUserExists() {
        ArtifactRequest request = new ArtifactRequest("Рушник", "Старий рушник", "url", 1920, "Київ", 1L);
        String email = "test@gmail.com";
        String name  = "Test User";
        User user     = User.builder().id(1L).email(email).name(name).build();
        Category category = Category.builder().id(1L).name("Одяг").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(artifactRepository.save(any(Artifact.class))).thenAnswer(inv -> {
            Artifact saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        ArtifactResponse response = artifactService.createArtifact(request, email, name);

        assertNotNull(response);
        assertEquals("Рушник", response.title());
        assertEquals("Одяг", response.categoryName());
        verify(artifactRepository, times(1)).save(any(Artifact.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createArtifact_CreatesNewUser_WhenUserNotFound() {
        ArtifactRequest request = new ArtifactRequest("Глечик", "Опис", "url", 1910, "Львів", 1L);
        String email = "new@gmail.com";
        String name  = "New User";
        User newUser  = User.builder().id(2L).email(email).name(name).build();
        Category cat  = Category.builder().id(1L).name("Побут").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(artifactRepository.save(any(Artifact.class))).thenAnswer(inv -> {
            Artifact saved = inv.getArgument(0);
            saved.setId(200L);
            return saved;
        });

        ArtifactResponse response = artifactService.createArtifact(request, email, name);

        assertNotNull(response);
        assertEquals("New User", response.ownerName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // createArtifact — негативні

    @Test
    void createArtifact_ThrowsResourceNotFoundException_WhenCategoryNotFound() {
        ArtifactRequest request = new ArtifactRequest("Рушник", "Опис", "url", 1920, "Київ", 99L);
        String email = "test@gmail.com";
        User user = User.builder().id(1L).email(email).name("User").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> artifactService.createArtifact(request, email, "User"));
        verify(artifactRepository, never()).save(any());
    }

    // deleteArtifact — позитивні

    @Test
    void deleteArtifact_Success_WhenOwnerDeletes() {
        String email = "owner@gmail.com";
        User owner = User.builder().id(1L).email(email).name("Owner").build();
        Artifact artifact = Artifact.builder().id(1L).title("Рушник").owner(owner).build();

        when(artifactRepository.findById(1L)).thenReturn(Optional.of(artifact));

        assertDoesNotThrow(() -> artifactService.deleteArtifact(1L, email));
        verify(artifactRepository, times(1)).delete(artifact);
    }

    // deleteArtifact — негативні

    @Test
    void deleteArtifact_ThrowsAccessDeniedException_WhenNotOwner() {
        User owner = User.builder().id(1L).email("owner@gmail.com").name("Owner").build();
        Artifact artifact = Artifact.builder().id(1L).title("Рушник").owner(owner).build();

        when(artifactRepository.findById(1L)).thenReturn(Optional.of(artifact));

        assertThrows(AccessDeniedException.class,
                () -> artifactService.deleteArtifact(1L, "other@gmail.com"));
        verify(artifactRepository, never()).delete(any());
    }

    @Test
    void deleteArtifact_ThrowsResourceNotFoundException_WhenArtifactNotFound() {
        when(artifactRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> artifactService.deleteArtifact(999L, "any@gmail.com"));
        verify(artifactRepository, never()).delete(any());
    }
}
