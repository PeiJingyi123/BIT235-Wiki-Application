package edu.bit235.wiki.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Category save(String name, String description) {
        Category category = new Category(name.trim(), description == null ? "" : description.trim());
        return categoryRepository.save(category);
    }

    public Category update(Long id, String name, String description) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
        category.setName(name.trim());
        category.setDescription(description == null ? "" : description.trim());
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    public boolean isValidName(String name) {
        return name != null && !name.isBlank() && name.trim().length() >= 2;
    }
}
