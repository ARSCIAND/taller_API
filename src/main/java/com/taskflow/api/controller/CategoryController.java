package com.taskflow.api.controller;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categorías", description = "Operaciones para consultar y administrar categorías.")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Devuelve todas las categorías registradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryResponseDTO.class))))
    })
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar categoría", description = "Busca una categoría por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría encontrada",
                    content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "El identificador tiene un formato inválido"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese identificador")
    })
    public ResponseEntity<CategoryResponseDTO> getCategoryById(
            @Parameter(description = "Identificador único de la categoría.", example = "1") @PathVariable Long id) {
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría", description = "Registra una categoría. La respuesta incluye su URL en Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada",
                    content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class)),
                    headers = @Header(name = "Location", description = "URL de la categoría recién creada")),
            @ApiResponse(responseCode = "400", description = "El cuerpo JSON no es válido"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<CategoryResponseDTO> createCategory(@RequestBody CategoryRequestDTO requestDTO) {
        CategoryResponseDTO created = categoryService.createCategory(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría", description = "Actualiza el nombre y la descripción de una categoría.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada",
                    content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "El identificador o el cuerpo JSON no son válidos"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese identificador"),
            @ApiResponse(responseCode = "409", description = "El nombre ya pertenece a otra categoría")
    })
    public ResponseEntity<CategoryResponseDTO> updateCategory(
            @Parameter(description = "Identificador único de la categoría.", example = "1") @PathVariable Long id,
            @RequestBody CategoryRequestDTO requestDTO) {
        return categoryService.updateCategory(id, requestDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría", description = "Elimina la categoría indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada", content = @Content),
            @ApiResponse(responseCode = "400", description = "El identificador tiene un formato inválido"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese identificador")
    })
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "Identificador único de la categoría.", example = "1") @PathVariable Long id) {
        if (!categoryService.deleteCategory(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
