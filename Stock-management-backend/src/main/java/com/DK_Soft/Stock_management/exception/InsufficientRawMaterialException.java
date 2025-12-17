package com.DK_Soft.Stock_management.exception;

import java.math.BigDecimal;

/**
 * Exception levée lorsque le stock de matière première est insuffisant pour une production
 */
public class InsufficientRawMaterialException extends BusinessException {
    
    public InsufficientRawMaterialException(String materialName, BigDecimal required, BigDecimal available) {
        super(String.format("Stock insuffisant pour %s. Requis: %s, Disponible: %s", 
                materialName, required, available));
    }
}

