package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.ExpositionRequest;
import org.example.dto.ExpositionResponse;
import org.example.service.ExpositionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expositions")
@RequiredArgsConstructor
@Tag(name = "Expositions API", description = "Управління експозиціями музею")
public class ExpositionController {

    private final ExpositionService expositionService;

    @Operation(summary = "Отримати всі експозиції")
    @ApiResponse(responseCode = "200", description = "Успішно отримано")
    @GetMapping
    public ResponseEntity<List<ExpositionResponse>> getAll() {
        return ResponseEntity.ok(expositionService.getAll());
    }

    @Operation(summary = "Отримати експозицію за ID")
    @ApiResponse(responseCode = "404", description = "Не знайдено")
    @GetMapping("/{id}")
    public ResponseEntity<ExpositionResponse> getById(
            @Parameter(description = "ID експозиції") @PathVariable Long id) {
        return ResponseEntity.ok(expositionService.getById(id));
    }

    @Operation(summary = "Створити експозицію", description = "Категорія необов'язкова. Вимагає Bearer JWT.")
    @ApiResponse(responseCode = "201", description = "Створено")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<ExpositionResponse> create(@Valid @RequestBody ExpositionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expositionService.create(request));
    }

    @Operation(summary = "Оновити експозицію")
    @ApiResponse(responseCode = "200", description = "Оновлено")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<ExpositionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ExpositionRequest request) {
        return ResponseEntity.ok(expositionService.update(id, request));
    }

    @Operation(summary = "Видалити експозицію")
    @ApiResponse(responseCode = "204", description = "Видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expositionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
