package com.example.BuildingMaterials.service;

import com.example.BuildingMaterials.entity.Category;
import com.example.BuildingMaterials.entity.Material;
import com.example.BuildingMaterials.repository.MaterialRepository;
import com.example.BuildingMaterials.repository.SupplyRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository repository;
    private final SupplyRepository supplyRepository;

    public MaterialService(MaterialRepository repository,
                           SupplyRepository supplyRepository) {
        this.repository = repository;
        this.supplyRepository = supplyRepository;
    }

    public List<Material> findAll() {
        return repository.findAll();
    }

    public List<Material> searchByName(String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNameContainingIgnoreCase(name);
    }

    public List<Material> filterByCategory(Category category) {
        if (category == null) {
            return repository.findAll();
        }
        return repository.findByCategory(category);
    }

    public Material save(Material material) {
        return repository.save(material);
    }

    public int countAffectedRecords(Long materialId) {
        return supplyRepository.countByMaterialId(materialId);
    }

    @Transactional
    public void delete(Material material) {
        // 1️⃣ FK → NULL
        supplyRepository.clearMaterialReferences(material.getId());

        // 2️⃣ удаляем материал
        repository.delete(material);
    }
}
