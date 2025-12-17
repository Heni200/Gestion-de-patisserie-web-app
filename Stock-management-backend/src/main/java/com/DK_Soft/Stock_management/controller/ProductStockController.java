package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.*;
import com.DK_Soft.Stock_management.service.ProductStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("product-stocks")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProductStockController {

    private final ProductStockService productStockService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductStockDto>> getAllProductStocks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        PageResponse<ProductStockDto> productStocks = productStockService.getAllProductStocks(page, size, keyword);
        return ResponseEntity.ok(productStocks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductStockDto> getProductStockById(@PathVariable Integer id) {
        ProductStockDto productStock = productStockService.getProductStockById(id);
        return ResponseEntity.ok(productStock);
    }

    @PostMapping
    public ResponseEntity<ProductStockDto> createProductStock(@RequestBody CreateProductStockRequest request) {
        ProductStockDto productStock = productStockService.createProductStock(request.getProductId(), request);
        return ResponseEntity.ok(productStock);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductStockDto> updateProductStock(@PathVariable Integer id, @RequestBody UpdateProductStockRequest request) {
        ProductStockDto productStock = productStockService.updateProductStock(id, request);
        return ResponseEntity.ok(productStock);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductStock(@PathVariable Integer id) {
        productStockService.deleteProductStock(id);
        return ResponseEntity.ok().build();
    }
}
