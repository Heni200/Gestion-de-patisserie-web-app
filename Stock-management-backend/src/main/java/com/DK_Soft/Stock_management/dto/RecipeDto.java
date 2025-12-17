package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDto {
    
    private Integer id;
    private Integer productId;
    private String productName;
    private Integer rawMaterialId;
    private String rawMaterialName;
    private BigDecimal quantityPerKg;
    private String unit;
}
