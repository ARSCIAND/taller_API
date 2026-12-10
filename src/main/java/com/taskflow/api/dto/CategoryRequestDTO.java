package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de entrada para crear o actualizar una categoría.")
public record CategoryRequestDTO(
        @Schema(description = "Nombre de la categoría.", example = "Trabajo") String name,
        @Schema(description = "Descripción de la categoría.", example = "Proyectos y entregables") String description
) {
}
