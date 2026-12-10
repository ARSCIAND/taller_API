package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una categoría.")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Size(max = 50, message = "El nombre de la categoría no puede superar los 50 caracteres")
        @Schema(description = "Obligatorio, no puede estar en blanco y admite hasta 50 caracteres.",
                example = "Trabajo", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 50) String name,
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Opcional; máximo 255 caracteres.", example = "Proyectos y entregables",
                maxLength = 255) String description
) {
}
