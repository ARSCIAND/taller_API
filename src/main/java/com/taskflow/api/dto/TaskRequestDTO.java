package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de entrada para crear o actualizar una tarea.")
public record TaskRequestDTO(
        @Schema(description = "Título de la tarea.", example = "Diseñar DTOs REST") String title,
        @Schema(description = "Descripción de la tarea.", example = "Documentar la API con OpenAPI") String description
) {
}
