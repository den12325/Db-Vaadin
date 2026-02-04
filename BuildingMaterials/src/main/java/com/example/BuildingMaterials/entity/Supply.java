package com.example.BuildingMaterials.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "supplies")
public class Supply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "material_id", nullable = true)
    private Material material;

    @ManyToOne
    @JoinColumn(name = "warehouse_id", nullable = true)
    private Warehouse warehouse;

    private LocalDate supplyDate;

    private Integer amount;

    // ===== Constructors =====
    public Supply() {
    }

    // ===== Getters & Setters =====
    public Long getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public LocalDate getSupplyDate() {
        return supplyDate;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public void setSupplyDate(LocalDate supplyDate) {
        this.supplyDate = supplyDate;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }
}
