package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.entity.RawMaterialStock;
import com.DK_Soft.Stock_management.exception.InsufficientRawMaterialException;
import com.DK_Soft.Stock_management.exception.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service de validation métier pour les opérations de stock
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockValidationService {

    /**
     * Valider que le stock est suffisant pour une opération
     * 
     * @param stock Le stock à vérifier
     * @param requiredQuantity La quantité requise
     * @throws InsufficientStockException si le stock est insuffisant
     */
    public void validateSufficientStock(RawMaterialStock stock, BigDecimal requiredQuantity) {
        if (stock == null) {
            throw new IllegalArgumentException("Stock cannot be null");
        }
        
        if (requiredQuantity == null || requiredQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Required quantity must be positive");
        }
        
        if (stock.getQuantity().compareTo(requiredQuantity) < 0) {
            log.warn("Insufficient stock for {}. Available: {}, Required: {}", 
                    stock.getRawMaterial().getName(), 
                    stock.getQuantity(), 
                    requiredQuantity);
            throw new InsufficientStockException(
                    stock.getRawMaterial().getName(),
                    stock.getQuantity(),
                    requiredQuantity
            );
        }
    }

    /**
     * Vérifier si le stock est en dessous du minimum
     * 
     * @param currentQuantity La quantité actuelle
     * @param minimumQuantity La quantité minimum
     * @return true si le stock est bas
     */
    public boolean isStockLow(BigDecimal currentQuantity, BigDecimal minimumQuantity) {
        if (currentQuantity == null || minimumQuantity == null) {
            return false;
        }
        return currentQuantity.compareTo(minimumQuantity) < 0;
    }

    /**
     * Calculer le pourcentage de stock restant
     *
     * @param currentQuantity La quantité actuelle
     * @param maximumQuantity La quantité maximum
     * @return Le pourcentage (0-100)
     */
    public BigDecimal calculateStockPercentage(BigDecimal currentQuantity, BigDecimal maximumQuantity) {
        if (currentQuantity == null || maximumQuantity == null || maximumQuantity.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return currentQuantity
                .divide(maximumQuantity, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Valider que le stock de matière première est suffisant
     *
     * @param stock Le stock à vérifier
     * @param quantityNeeded La quantité nécessaire
     * @param materialName Le nom de la matière première
     * @throws InsufficientRawMaterialException si le stock est insuffisant
     */
    public void validateSufficientRawMaterialStock(RawMaterialStock stock, BigDecimal quantityNeeded, String materialName) {
        if (stock.getQuantity().compareTo(quantityNeeded) < 0) {
            log.error("Stock insuffisant pour la matière première {}. Stock disponible: {}, Quantité nécessaire: {}",
                    materialName, stock.getQuantity(), quantityNeeded);
            throw new InsufficientRawMaterialException(materialName, quantityNeeded, stock.getQuantity());
        }
    }

    /**
     * Valider qu'une quantité est positive
     *
     * @param quantity La quantité à valider
     * @param fieldName Le nom du champ pour le message d'erreur
     * @throws IllegalArgumentException si la quantité n'est pas positive
     */
    public void validatePositiveQuantity(BigDecimal quantity, String fieldName) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " doit être positif");
        }
    }

    /**
     * Valider qu'une quantité est positive
     *
     * @param quantity La quantité à valider
     * @param fieldName Le nom du champ pour le message d'erreur
     * @throws IllegalArgumentException si la quantité n'est pas positive
     */
    public void validatePositiveQuantity(Integer quantity, String fieldName) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(fieldName + " doit être positif");
        }
    }
}

