package com.example.BuildingMaterials.repository;

import com.example.BuildingMaterials.entity.Supply;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SupplyRepository extends JpaRepository<Supply, Long> {

    int countByMaterialId(Long materialId);

    @Modifying
    @Transactional
    @Query("update Supply s set s.material = null where s.material.id = :materialId")
    int clearMaterialReferences(Long materialId);

    int countByWarehouseId(Long warehouseId);

    @Modifying
    @Transactional
    @Query("update Supply s set s.warehouse = null where s.warehouse.id = :warehouseId")
    int clearWarehouseReferences(Long warehouseId);
}
