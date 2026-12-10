package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Formato estándar para los errores de la API.")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(
        @Schema(description = "Código HTTP de la respuesta.", example = "400") int status,
        @Schema(description = "Tipo de error.", example = "Error de validación") String error,
        @Schema(description = "Descripción del error.", example = "El título no puede estar vacío") String message,
        @Schema(description = "Ruta que generó el error.", example = "/api/v1/tasks") String path,
        @Schema(description = "Fecha y hora del error.", example = "2026-12-02T15:30:00") LocalDateTime timestamp,
        @Schema(description = "Errores asociados a cada campo inválido.") Map<String, String> validationErrors
) {
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}
