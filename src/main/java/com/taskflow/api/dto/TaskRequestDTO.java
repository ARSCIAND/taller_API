package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una tarea.")
public record TaskRequestDTO(
        @NotBlank(message = "El título de la tarea no puede estar vacío")
        @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
        @Schema(description = "Obligatorio; no puede estar en blanco y debe tener entre 3 y 100 caracteres.",
                example = "Diseñar DTOs REST", requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 3, maxLength = 100)
        String title,
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        @Schema(description = "Opcional; máximo 500 caracteres.", example = "Documentar la API con OpenAPI",
                maxLength = 500)
        String description
) {
}
