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
public class MonthlySalesDto {

    private Integer month;
    private Integer year;
    private BigDecimal totalSales;
    private BigDecimal totalPurchases;
    private BigDecimal profit;
    private Integer numberOfSales;
    private Integer numberOfPurchases;
}
