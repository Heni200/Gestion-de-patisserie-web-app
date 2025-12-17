package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Integer> {
    
    List<Recipe> findByProductId(Integer productId);
    
    @Query("SELECT r FROM Recipe r WHERE r.product.id = :productId")
    List<Recipe> findByProductIdWithDetails(@Param("productId") Integer productId);
    
    @Query("SELECT r FROM Recipe r WHERE r.rawMaterial.id = :rawMaterialId")
    List<Recipe> findByRawMaterialId(@Param("rawMaterialId") Integer rawMaterialId);
    
    void deleteByProductId(Integer productId);
}
