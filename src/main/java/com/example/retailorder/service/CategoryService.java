package com.example.retailorder.service;

import com.example.retailorder.model.Category;
import com.example.retailorder.repository.CategoryRepository;
import com.example.retailorder.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Constructor injection
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Get all active categories
    public List<Category> getAllCategories() {
        return categoryRepository.findByIsActiveTrue();
    }

    // Get category by ID
    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found with id: " + id));
    }

    // Create category
    public Category createCategory(Category category) {

        return categoryRepository.save(category);
    }

    // Update category
    public Category updateCategory(Long id, Category updatedCategory) {

        Category category = getCategoryById(id);

        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    // Soft delete category
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        category.setActive(false);

        categoryRepository.save(category);
    }

}
