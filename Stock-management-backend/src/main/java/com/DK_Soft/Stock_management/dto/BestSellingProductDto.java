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
public class BestSellingProductDto {

    private Integer productId;
    private String productName;
    private String categoryName;
    private BigDecimal totalQuantitySold;
    private BigDecimal totalRevenue;
    private Integer month;
    private Integer year;
}
