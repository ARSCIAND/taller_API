package com.taskflow.api.controller;

import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.service.TaskStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@Tag(name = "Estadísticas", description = "Indicadores agregados sobre las tareas.")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService) {
        this.taskStatsService = taskStatsService;
    }

    @GetMapping
    @Operation(summary = "Consultar estadísticas", description = "Calcula el total de tareas, completadas y pendientes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estadísticas calculadas",
                    content = @Content(schema = @Schema(implementation = TaskStatsResponse.class))),
            @ApiResponse(responseCode = "401", description = "Se requiere un token Bearer válido",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public TaskStatsResponse getStats() {
        return taskStatsService.calculateStats();
    }
}
