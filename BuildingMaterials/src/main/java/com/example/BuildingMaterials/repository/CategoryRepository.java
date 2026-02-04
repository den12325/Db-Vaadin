package com.example.BuildingMaterials.repository;

import com.example.BuildingMaterials.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT COUNT(m) FROM Material m WHERE m.category.id = :categoryId")
    int countMaterialsByCategory(Long categoryId);

    @Modifying
    @Query("UPDATE Material m SET m.category = NULL WHERE m.category.id = :categoryId")
    void setMaterialsCategoryNull(Long categoryId);
}
