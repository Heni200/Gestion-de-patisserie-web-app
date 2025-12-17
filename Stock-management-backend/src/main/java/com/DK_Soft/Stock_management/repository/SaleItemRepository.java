package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    @Modifying
    @Query("DELETE FROM SaleItem si WHERE si.sale.id = :saleId")
    void deleteBySaleId(@Param("saleId") Integer saleId);

    @Query("SELECT si FROM SaleItem si WHERE si.sale.id = :saleId")
    List<SaleItem> findBySaleId(@Param("saleId") Integer saleId);
}