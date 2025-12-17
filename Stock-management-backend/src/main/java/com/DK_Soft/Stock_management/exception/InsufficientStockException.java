package com.DK_Soft.Stock_management.exception;

import java.math.BigDecimal;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
    
    public InsufficientStockException(String itemName, BigDecimal available, BigDecimal required) {
        super(String.format("Insufficient stock for %s. Available: %s, Required: %s", 
                itemName, available, required));
    }
}

