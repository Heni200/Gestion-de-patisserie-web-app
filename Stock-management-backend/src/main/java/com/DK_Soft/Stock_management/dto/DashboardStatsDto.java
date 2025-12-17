package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private BigDecimal totalSalesAmount;
    private BigDecimal totalPurchasesAmount;
    private BigDecimal totalUnpaidSales;
    private BigDecimal totalUnpaidPurchases;
    private Integer totalCustomers;
    private Integer totalSuppliers;
    private Integer totalProducts;
    private Integer totalRawMaterials;
    private Integer lowStockProducts;
    private Integer lowStockRawMaterials;

    private List<BestSellingProductDto> bestSellingProducts;
    private List<TopCustomerDto> topCustomers;
    private List<MonthlySalesDto> monthlySales;
}
