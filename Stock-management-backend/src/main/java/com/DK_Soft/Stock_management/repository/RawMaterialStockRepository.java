package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.RawMaterialStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RawMaterialStockRepository extends JpaRepository<RawMaterialStock, Integer> {
    Optional<RawMaterialStock> findByRawMaterialId(Integer rawMaterialId);
    
    @Query("SELECT rms FROM RawMaterialStock rms WHERE rms.quantity <= rms.minimumQuantity")
    List<RawMaterialStock> findLowStockItems();
    
    @Query("SELECT rms FROM RawMaterialStock rms JOIN FETCH rms.rawMaterial rm WHERE " +
           "LOWER(rm.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<RawMaterialStock> findByKeyword(String keyword, Pageable pageable);
}
