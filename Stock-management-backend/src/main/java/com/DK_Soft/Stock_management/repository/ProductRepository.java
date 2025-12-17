package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    Optional<Product> findByName(String name);
    
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.category.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> findByKeyword(String keyword, Pageable pageable);
    
    @Query("SELECT p, SUM(si.quantity) as totalSold FROM Product p " +
           "JOIN p.saleItems si JOIN si.sale s " +
           "WHERE MONTH(s.createdDate) = :month AND YEAR(s.createdDate) = :year " +
           "GROUP BY p ORDER BY totalSold DESC")
    List<Object[]> findBestSellingProductsByMonth(int month, int year);
    
    List<Product> findByCategoryId(Integer categoryId);
    
    Page<Product> findByCategoryId(Integer categoryId, Pageable pageable);
}
