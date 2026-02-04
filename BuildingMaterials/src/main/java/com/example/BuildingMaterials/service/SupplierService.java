package com.example.BuildingMaterials.service;

import com.example.BuildingMaterials.entity.Supplier;
import com.example.BuildingMaterials.repository.MaterialRepository;
import com.example.BuildingMaterials.repository.SupplierRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository repository;
    private final MaterialRepository materialRepository;

    public SupplierService(SupplierRepository repository,
                           MaterialRepository materialRepository) {
        this.repository = repository;
        this.materialRepository = materialRepository;
    }

    public List<Supplier> findAll() {
        return repository.findAll();
    }

    public List<Supplier> search(String filter) {
        if (filter == null || filter.isEmpty()) {
            return findAll();
        }
        return repository.findByNameContainingIgnoreCase(filter);
    }

    public Supplier save(Supplier supplier) {
        return repository.save(supplier);
    }

    public int countAffectedRecords(Long supplierId) {
        return materialRepository.countBySupplierId(supplierId);
    }

    @Transactional
    public void delete(Supplier supplier) {
        materialRepository.clearSupplierReferences(supplier.getId());
        repository.delete(supplier);
    }
}
