package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.ArtifactRequest;
import org.example.dto.ArtifactResponse;
import org.example.service.ArtifactService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/v1/artifacts")
@RequiredArgsConstructor
@Tag(name = "Artifacts API", description = "Управління музейними експонатами")
public class ArtifactController {

    private final ArtifactService artifactService;

    @Operation(summary = "Отримати всі експонати", description = "Повертає список експонатів з можливістю фільтрації за роком.")
    @ApiResponse(responseCode = "200", description = "Успішно отримано")
    @GetMapping
    public ResponseEntity<List<ArtifactResponse>> getAllArtifacts(
            @Parameter(description = "Рік створення для фільтрації") @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(artifactService.getAllArtifacts(year));
    }

    @Operation(summary = "Додати експонат", description = "Створює новий запис. Вимагає Bearer JWT токен.")
    @ApiResponse(responseCode = "201", description = "Експонат створено")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @PostMapping
    public ResponseEntity<ArtifactResponse> createArtifact(
            @Valid @RequestBody ArtifactRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken auth) {

        String userEmail = (String) auth.getTokenAttributes().get("email");
        String userName = (String) auth.getTokenAttributes().getOrDefault("name", "Unknown");

        ArtifactResponse response = artifactService.createArtifact(request, userEmail, userName);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Видалити експонат", description = "Видаляє запис за ID. Тільки для власника.")
    @ApiResponse(responseCode = "204", description = "Успішно видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponse(responseCode = "403", description = "Доступ заборонено (не власник)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArtifact(
            @Parameter(description = "ID експонату") @PathVariable Long id,
            @Parameter(hidden = true) JwtAuthenticationToken auth) {

        String userEmail = (String) auth.getTokenAttributes().get("email");
        artifactService.deleteArtifact(id, userEmail);

        return ResponseEntity.noContent().build();
    }
}