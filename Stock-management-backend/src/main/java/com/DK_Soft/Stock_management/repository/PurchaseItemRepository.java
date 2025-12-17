package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Integer> {
    List<PurchaseItem> findByPurchaseId(Integer purchaseId);
    List<PurchaseItem> findByRawMaterialId(Integer rawMaterialId);
}
