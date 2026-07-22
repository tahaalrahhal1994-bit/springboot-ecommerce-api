package com.store.ecommerce.services;

import com.store.ecommerce.entities.Category;
import com.store.ecommerce.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(
            CategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    public Category createCategory(
            String name,
            String description
    ) {
        validateName(name);

        String normalizedName = name.trim();

        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new IllegalArgumentException(
                    "Category name already exists"
            );
        }

        Category category = new Category(
                normalizedName,
                normalizeDescription(description)
        );

        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Category not found with id: " + id
                        )
                );
    }

    public Category updateCategory(
            Long id,
            String name,
            String description
    ) {
        validateName(name);

        Category category = getCategoryById(id);

        String normalizedName = name.trim();

        categoryRepository.findByNameIgnoreCase(normalizedName)
                .filter(existingCategory ->
                        !existingCategory.getId().equals(id)
                )
                .ifPresent(existingCategory -> {
                    throw new IllegalArgumentException(
                            "Category name already exists"
                    );
                });

        category.setName(normalizedName);
        category.setDescription(
                normalizeDescription(description)
        );

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);

        categoryRepository.delete(category);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name is required"
            );
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 100 characters"
            );
        }
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        if (description.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 500 characters"
            );
        }

        return description.trim();
    }
}