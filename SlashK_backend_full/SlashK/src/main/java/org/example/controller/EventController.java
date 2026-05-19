package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.EventRequest;
import org.example.dto.EventResponse;
import org.example.model.EventType;
import org.example.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Tag(name = "Events API", description = "Управління івентами та виставками (EXHIBITION / EVENT)")
public class EventController {

    private final EventService eventService;

    @Operation(
            summary = "Отримати всі івенти/виставки",
            description = "Можна фільтрувати за expositionId та/або типом (EXHIBITION, EVENT)"
    )
    @GetMapping
    public ResponseEntity<List<EventResponse>> getAll(
            @Parameter(description = "ID експозиції") @RequestParam(required = false) Long expositionId,
            @Parameter(description = "Тип: EXHIBITION або EVENT") @RequestParam(required = false) EventType type) {
        return ResponseEntity.ok(eventService.getAll(expositionId, type));
    }

    @Operation(summary = "Отримати івент за ID")
    @ApiResponse(responseCode = "404", description = "Не знайдено")
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    @Operation(summary = "Створити івент або виставку", description = "Вимагає Bearer JWT.")
    @ApiResponse(responseCode = "201", description = "Створено")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.create(request));
    }

    @Operation(summary = "Видалити івент")
    @ApiResponse(responseCode = "204", description = "Видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
