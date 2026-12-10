package com.taskflow.api.service;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(CategoryResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public Optional<CategoryResponseDTO> getCategoryById(Long id) {
        return categoryRepository.findById(id).map(CategoryResponseDTO::fromEntity);
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO) {
        String name = requestDTO.name();
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la categoría es obligatorio");
        }
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con el nombre: " + name);
        }
        Category category = new Category(name, requestDTO.description());
        return CategoryResponseDTO.fromEntity(categoryRepository.save(category));
    }

    @Transactional
    public Optional<CategoryResponseDTO> updateCategory(Long id, CategoryRequestDTO requestDTO) {
        return categoryRepository.findById(id).map(category -> {
            String name = requestDTO.name();
            if (name == null || name.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la categoría es obligatorio");
            }
            if (!category.getName().equalsIgnoreCase(name)
                    && categoryRepository.existsByNameIgnoreCase(name)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con el nombre: " + name);
            }
            category.setName(name);
            category.setDescription(requestDTO.description());
            return CategoryResponseDTO.fromEntity(categoryRepository.save(category));
        });
    }

    @Transactional
    public boolean deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
