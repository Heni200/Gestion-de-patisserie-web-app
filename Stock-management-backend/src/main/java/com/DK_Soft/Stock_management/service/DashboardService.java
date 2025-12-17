package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.*;
import com.DK_Soft.Stock_management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final SaleRepository saleRepository;
    private final PurchaseRepository purchaseRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final ProductStockRepository productStockRepository;
    private final RawMaterialStockRepository rawMaterialStockRepository;
    private final CustomerService customerService;
    private final ProductService productService;

    public DashboardStatsDto getDashboardStats() {
        // Calculs des totaux
        BigDecimal totalSalesAmount = calculateTotalSalesAmount();
        BigDecimal totalPurchasesAmount = calculateTotalPurchasesAmount();
        BigDecimal totalUnpaidSales = calculateTotalUnpaidSales();
        BigDecimal totalUnpaidPurchases = calculateTotalUnpaidPurchases();

        // Comptages
        Integer totalCustomers = Math.toIntExact(customerRepository.count());
        Integer totalSuppliers = Math.toIntExact(supplierRepository.count());
        Integer totalProducts = Math.toIntExact(productRepository.count());
        Integer totalRawMaterials = Math.toIntExact(rawMaterialRepository.count());
        Integer lowStockProducts = productStockRepository.findLowStockItems().size();
        Integer lowStockRawMaterials = rawMaterialStockRepository.findLowStockItems().size();

        // Données pour les graphiques
        List<BestSellingProductDto> bestSellingProducts = getCurrentMonthBestSellingProducts();
        List<TopCustomerDto> topCustomers = getCurrentMonthTopCustomers();
        List<MonthlySalesDto> monthlySales = getLast12MonthsSales();

        return DashboardStatsDto.builder()
                .totalSalesAmount(totalSalesAmount)
                .totalPurchasesAmount(totalPurchasesAmount)
                .totalUnpaidSales(totalUnpaidSales)
                .totalUnpaidPurchases(totalUnpaidPurchases)
                .totalCustomers(totalCustomers)
                .totalSuppliers(totalSuppliers)
                .totalProducts(totalProducts)
                .totalRawMaterials(totalRawMaterials)
                .lowStockProducts(lowStockProducts)
                .lowStockRawMaterials(lowStockRawMaterials)
                .bestSellingProducts(bestSellingProducts)
                .topCustomers(topCustomers)
                .monthlySales(monthlySales)
                .build();
    }

    private BigDecimal calculateTotalSalesAmount() {
        return saleRepository.findAll()
                .stream()
                .map(sale -> sale.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalPurchasesAmount() {
        return purchaseRepository.findAll()
                .stream()
                .map(purchase -> purchase.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalUnpaidSales() {
        return saleRepository.findUnpaidSales(Pageable.unpaged())
                .getContent()
                .stream()
                .map(sale -> sale.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalUnpaidPurchases() {
        return purchaseRepository.findUnpaidPurchases()
                .stream()
                .map(purchase -> purchase.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<BestSellingProductDto> getCurrentMonthBestSellingProducts() {
        LocalDateTime now = LocalDateTime.now();
        return productService.getBestSellingProductsByMonth(now.getMonthValue(), now.getYear())
                .stream()
                .limit(5) // Top 5 produits
                .toList();
    }

    private List<TopCustomerDto> getCurrentMonthTopCustomers() {
        LocalDateTime now = LocalDateTime.now();
        return customerService.getTopCustomersByMonth(now.getMonthValue(), now.getYear())
                .stream()
                .limit(5) // Top 5 clients
                .toList();
    }

    private List<MonthlySalesDto> getLast12MonthsSales() {
        List<MonthlySalesDto> monthlySales = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 11; i >= 0; i--) {
            YearMonth yearMonth = YearMonth.from(now.minusMonths(i));
            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

            List<com.DK_Soft.Stock_management.entity.Sale> sales = saleRepository.findByDateRange(startOfMonth, endOfMonth);
            List<com.DK_Soft.Stock_management.entity.Purchase> purchases = purchaseRepository.findByDateRange(startOfMonth, endOfMonth);

            BigDecimal totalSales = sales.stream()
                    .map(sale -> sale.getTotalAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalPurchases = purchases.stream()
                    .map(purchase -> purchase.getTotalAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal profit = totalSales.subtract(totalPurchases);

            MonthlySalesDto monthlyData = MonthlySalesDto.builder()
                    .month(yearMonth.getMonthValue())
                    .year(yearMonth.getYear())
                    .totalSales(totalSales)
                    .totalPurchases(totalPurchases)
                    .profit(profit)
                    .numberOfSales(sales.size())
                    .numberOfPurchases(purchases.size())
                    .build();

            monthlySales.add(monthlyData);
        }

        return monthlySales;
    }

    public List<BestSellingProductDto> getBestSellingProductsByMonth(int month, int year) {
        return productService.getBestSellingProductsByMonth(month, year);
    }

    public List<TopCustomerDto> getTopCustomersByMonth(int month, int year) {
        return customerService.getTopCustomersByMonth(month, year);
    }

    public List<TopCustomerDto> getCustomersWithUnpaidAmounts() {
        return customerService.getCustomersWithUnpaidAmounts();
    }
}
