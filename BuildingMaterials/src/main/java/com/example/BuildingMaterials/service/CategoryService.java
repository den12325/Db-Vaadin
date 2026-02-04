package com.example.BuildingMaterials.service;

import com.example.BuildingMaterials.entity.Category;
import com.example.BuildingMaterials.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> findAll() {
        return repository.findAll();
    }

    public Category save(Category category) {
        return repository.save(category);
    }

    public void delete(Category category) {
        repository.delete(category);
    }

    public int countAffectedRecords(Long categoryId) {
        return repository.countMaterialsByCategory(categoryId);
    }

    @Transactional
    public void deleteCategoryAndDetachMaterials(Long categoryId) {
        repository.setMaterialsCategoryNull(categoryId);
        repository.deleteById(categoryId);
    }
}
