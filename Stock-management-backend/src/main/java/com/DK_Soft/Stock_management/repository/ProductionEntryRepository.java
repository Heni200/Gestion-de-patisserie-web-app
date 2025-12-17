package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.ProductionEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductionEntryRepository extends JpaRepository<ProductionEntry, Long> {
    
    /**
     * Trouver toutes les entrées de production avec le produit chargé
     */
    @Query("SELECT pe FROM ProductionEntry pe JOIN FETCH pe.product ORDER BY pe.productionDate DESC")
    Page<ProductionEntry> findAllWithProduct(Pageable pageable);
    
    /**
     * Trouver toutes les entrées de production par produit
     */
    Page<ProductionEntry> findByProductIdOrderByProductionDateDesc(Integer productId, Pageable pageable);
    
    /**
     * Trouver les entrées de production par période
     */
    @Query("SELECT pe FROM ProductionEntry pe WHERE pe.productionDate BETWEEN :startDate AND :endDate ORDER BY pe.productionDate DESC")
    Page<ProductionEntry> findByProductionDateBetween(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate, 
            Pageable pageable
    );
    
    /**
     * Calculer la quantité totale produite pour un produit
     */
    @Query("SELECT COALESCE(SUM(pe.quantity), 0) FROM ProductionEntry pe WHERE pe.product.id = :productId")
    Integer getTotalProducedQuantityByProduct(@Param("productId") Integer productId);
    
    /**
     * Calculer la quantité totale produite pour un produit dans une période
     */
    @Query("SELECT COALESCE(SUM(pe.quantity), 0) FROM ProductionEntry pe WHERE pe.product.id = :productId AND pe.productionDate BETWEEN :startDate AND :endDate")
    Integer getTotalProducedQuantityByProductAndPeriod(
            @Param("productId") Integer productId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Rechercher les entrées de production par mot-clé (nom du produit) avec le produit chargé
     */
    @Query("SELECT pe FROM ProductionEntry pe JOIN FETCH pe.product WHERE " +
           "LOWER(pe.product.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ProductionEntry> findByKeywordWithProduct(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Rechercher les entrées de production par mot-clé (nom du produit)
     */
    @Query("SELECT pe FROM ProductionEntry pe WHERE " +
           "LOWER(pe.product.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ProductionEntry> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Trouver les dernières entrées de production
     */
    List<ProductionEntry> findTop10ByOrderByCreatedDateDesc();
    
    /**
     * Requête native pour récupérer toutes les entrées avec les informations du produit
     */
    @Query(value = "SELECT pe.*, p.name as product_name FROM production_entries pe " +
                   "LEFT JOIN products p ON pe.product_id = p.id " +
                   "ORDER BY pe.production_date DESC",
           countQuery = "SELECT COUNT(*) FROM production_entries pe",
           nativeQuery = true)
    Page<ProductionEntry> findAllWithProductNative(Pageable pageable);
}
