package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.ProductionRawMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionRawMaterialRepository extends JpaRepository<ProductionRawMaterial, Integer> {
    
    List<ProductionRawMaterial> findByProductionEntryId(Integer productionEntryId);
}

