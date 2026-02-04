package com.example.BuildingMaterials.service;

import com.example.BuildingMaterials.entity.Warehouse;
import com.example.BuildingMaterials.repository.MaterialRepository;
import com.example.BuildingMaterials.repository.SupplyRepository;
import com.example.BuildingMaterials.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseRepository repository;
    private final SupplyRepository supplyRepository;

    public WarehouseService(WarehouseRepository repository,
                            SupplyRepository supplyRepository) {
        this.repository = repository;
        this.supplyRepository = supplyRepository;
    }

    public List<Warehouse> findAll() {
        return repository.findAll();
    }

    public List<Warehouse> search(String filter) {
        if (filter == null || filter.isEmpty()) {
            return findAll();
        }
        return repository.findByNameContainingIgnoreCase(filter);
    }

    public Warehouse save(Warehouse warehouse) {
        return repository.save(warehouse);
    }

    public int countAffectedRecords(Long warehouseId) {
        return supplyRepository.countByWarehouseId(warehouseId);
    }

    @Transactional
    public void delete(Warehouse warehouse) {
        supplyRepository.clearWarehouseReferences(warehouse.getId());
        repository.delete(warehouse);
    }
}
