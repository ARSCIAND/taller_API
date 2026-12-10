package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Salud", description = "Comprobaciones sencillas del estado de la API.")
@SecurityRequirement(name = "bearerAuth")
public class HealthCheckController {

    @GetMapping
    @Operation(summary = "Comprobar disponibilidad", description = "Devuelve el estado y la fecha actual del servicio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El servicio está disponible",
                    content = @Content(schema = @Schema(type = "object",
                            example = "{\"status\":\"UP\",\"service\":\"Taskflow API\",\"timestamp\":\"2026-12-02T15:30:00\"}"))),
            @ApiResponse(responseCode = "401", description = "Se requiere un token Bearer válido",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "Taskflow API",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/mensaje")
    @Operation(summary = "Repetir mensaje", description = "Devuelve el valor recibido en el parámetro mensaje.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje recibido",
                    content = @Content(schema = @Schema(type = "string", example = "Hola TaskFlow"))),
            @ApiResponse(responseCode = "400", description = "Falta el parámetro mensaje",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Se requiere un token Bearer válido",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public String Mensaje(
            @Parameter(description = "Texto que debe devolver la API.", example = "Hola TaskFlow")
            @RequestParam String mensaje) {
        return mensaje;
    }
}
