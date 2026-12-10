package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acceso para autenticar las siguientes solicitudes.")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado.", example = "eyJhbGciOiJIUzI1NiJ9...") String token,
        @Schema(description = "Esquema que debe usarse en Authorization.", example = "Bearer") String tokenType
) {
    public AuthResponseDTO(String token) {
        this(token, "Bearer");
    }
}
