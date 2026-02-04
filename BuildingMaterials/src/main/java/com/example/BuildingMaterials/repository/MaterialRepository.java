package com.example.BuildingMaterials.repository;

import com.example.BuildingMaterials.entity.Material;
import com.example.BuildingMaterials.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByNameContainingIgnoreCase(String name);

    List<Material> findByCategory(Category category);

    int countBySupplierId(Long supplierId);

    @Modifying
    @Query("UPDATE Material m SET m.supplier = null WHERE m.supplier.id = :supplierId")
    void clearSupplierReferences(Long supplierId);
}
