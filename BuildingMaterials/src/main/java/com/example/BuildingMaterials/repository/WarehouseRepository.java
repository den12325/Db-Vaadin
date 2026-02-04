package com.example.BuildingMaterials.repository;

import com.example.BuildingMaterials.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findByNameContainingIgnoreCase(String name);
}
