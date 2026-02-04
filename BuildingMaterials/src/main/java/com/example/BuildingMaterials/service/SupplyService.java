package com.example.BuildingMaterials.service;

import com.example.BuildingMaterials.entity.Supply;
import com.example.BuildingMaterials.repository.SupplyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplyService {

    private final SupplyRepository repository;

    public SupplyService(SupplyRepository repository) {
        this.repository = repository;
    }

    public List<Supply> findAll() {
        return repository.findAll();
    }

    public Supply save(Supply supply) {
        return repository.save(supply);
    }

    public void delete(Supply supply) {
        repository.delete(supply);
    }
}
