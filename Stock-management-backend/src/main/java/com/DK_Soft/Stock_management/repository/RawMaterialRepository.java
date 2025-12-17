package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.RawMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RawMaterialRepository extends JpaRepository<RawMaterial, Integer> {
    Optional<RawMaterial> findByName(String name);
    
    @Query("SELECT rm FROM RawMaterial rm WHERE " +
           "LOWER(rm.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(rm.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(rm.unit) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<RawMaterial> findByKeyword(String keyword, Pageable pageable);
}
