package com.DK_Soft.Stock_management.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRecipeRequest {
    
    @NotNull(message = "Product ID is required")
    private Integer productId;
    
    @NotNull(message = "Raw Material ID is required")
    private Integer rawMaterialId;
    
    @NotNull(message = "Quantity per kg is required")
    @DecimalMin(value = "0.001", message = "Quantity must be greater than 0")
    private BigDecimal quantityPerKg;
    
    @NotBlank(message = "Unit is required")
    private String unit;
}
