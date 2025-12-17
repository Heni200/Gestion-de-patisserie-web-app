package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.BestSellingProductDto;
import com.DK_Soft.Stock_management.dto.DashboardStatsDto;
import com.DK_Soft.Stock_management.dto.TopCustomerDto;
import com.DK_Soft.Stock_management.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/best-selling-products")
    public ResponseEntity<List<BestSellingProductDto>> getBestSellingProductsByMonth(
            @RequestParam(name = "month") int month,
            @RequestParam(name = "year") int year
    ) {
        return ResponseEntity.ok(dashboardService.getBestSellingProductsByMonth(month, year));
    }

    @GetMapping("/top-customers")
    public ResponseEntity<List<TopCustomerDto>> getTopCustomersByMonth(
            @RequestParam(name = "month") int month,
            @RequestParam(name = "year") int year
    ) {
        return ResponseEntity.ok(dashboardService.getTopCustomersByMonth(month, year));
    }

    @GetMapping("/customers-unpaid")
    public ResponseEntity<List<TopCustomerDto>> getCustomersWithUnpaidAmounts() {
        return ResponseEntity.ok(dashboardService.getCustomersWithUnpaidAmounts());
    }
}
