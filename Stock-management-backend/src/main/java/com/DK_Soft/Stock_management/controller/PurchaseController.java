package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.PurchaseDto;
import com.DK_Soft.Stock_management.service.PurchaseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("purchases")
@RequiredArgsConstructor
@Tag(name = "Purchase")
@PreAuthorize("hasRole('ADMIN')")
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public ResponseEntity<PurchaseDto> savePurchase(
            @Valid @RequestBody PurchaseDto purchaseDto
    ) {
        return ResponseEntity.ok(purchaseService.save(purchaseDto));
    }

    @PutMapping("/{purchase-id}")
    public ResponseEntity<PurchaseDto> updatePurchase(
            @PathVariable("purchase-id") Integer purchaseId,
            @Valid @RequestBody PurchaseDto purchaseDto
    ) {
        return ResponseEntity.ok(purchaseService.update(purchaseId, purchaseDto));
    }

    @GetMapping("/{purchase-id}")
    public ResponseEntity<PurchaseDto> findPurchaseById(
            @PathVariable("purchase-id") Integer purchaseId
    ) {
        return ResponseEntity.ok(purchaseService.findById(purchaseId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<PurchaseDto>> findAllPurchases(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(purchaseService.findByKeyword(keyword, page, size));
        } else {
            return ResponseEntity.ok(purchaseService.findAllPurchases(page, size));
        }
    }

    @GetMapping("/by-supplier/{supplier-id}")
    public ResponseEntity<List<PurchaseDto>> findPurchasesBySupplier(
            @PathVariable("supplier-id") Integer supplierId
    ) {
        return ResponseEntity.ok(purchaseService.findPurchasesBySupplier(supplierId));
    }

    @GetMapping("/unpaid")
    public ResponseEntity<List<PurchaseDto>> findUnpaidPurchases() {
        return ResponseEntity.ok(purchaseService.findUnpaidPurchases());
    }

    @GetMapping("/by-date-range")
    public ResponseEntity<List<PurchaseDto>> findPurchasesByDateRange(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        return ResponseEntity.ok(purchaseService.findPurchasesByDateRange(startDate, endDate));
    }

    @DeleteMapping("/{purchase-id}")
    public ResponseEntity<Void> deletePurchase(
            @PathVariable("purchase-id") Integer purchaseId
    ) {
        purchaseService.delete(purchaseId);
        return ResponseEntity.noContent().build();
    }
}
