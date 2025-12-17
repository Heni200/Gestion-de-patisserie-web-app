package com.DK_Soft.Stock_management.constants;

import java.math.BigDecimal;

/**
 * Constantes pour la gestion du stock
 */
public final class StockConstants {
    
    private StockConstants() {
        // Prevent instantiation
    }
    
    // Valeurs par défaut pour les stocks
    public static final BigDecimal DEFAULT_MINIMUM_QUANTITY = BigDecimal.valueOf(10);
    public static final BigDecimal DEFAULT_MAXIMUM_QUANTITY = BigDecimal.valueOf(1000);
    public static final BigDecimal ZERO_QUANTITY = BigDecimal.ZERO;
    
    // Seuils d'alerte
    public static final int LOW_STOCK_PERCENTAGE = 20;
    public static final int CRITICAL_STOCK_PERCENTAGE = 10;
    
    // Limites de validation
    public static final int MAX_NOTES_LENGTH = 500;
    public static final int MAX_NAME_LENGTH = 100;
    
    // Messages système
    public static final String SYSTEM_USER = "SYSTEM";
}

