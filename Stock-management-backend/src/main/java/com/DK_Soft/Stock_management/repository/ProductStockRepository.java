package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.ProductStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductStockRepository extends JpaRepository<ProductStock, Integer> {

    @Query("SELECT ps FROM ProductStock ps JOIN FETCH ps.product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ProductStock> findByKeyword(String keyword, Pageable pageable);

    @Query("SELECT ps FROM ProductStock ps WHERE ps.product.id = :productId")
    ProductStock findByProductId(@Param("productId") Integer productId);

    @Query("SELECT ps FROM ProductStock ps WHERE ps.quantity <= ps.minimumQuantity")
    List<ProductStock> findLowStockItems();
}