package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {
    Optional<Purchase> findByPurchaseNumber(String purchaseNumber);
    
    List<Purchase> findBySupplierId(Integer supplierId);
    
    @Query("SELECT p FROM Purchase p JOIN FETCH p.supplier s WHERE " +
           "LOWER(p.purchaseNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Purchase> findByKeyword(String keyword, Pageable pageable);
    
    @Query("SELECT p FROM Purchase p WHERE p.createdDate BETWEEN :startDate AND :endDate")
    List<Purchase> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT p FROM Purchase p WHERE p.paid = false")
    List<Purchase> findUnpaidPurchases();
}
