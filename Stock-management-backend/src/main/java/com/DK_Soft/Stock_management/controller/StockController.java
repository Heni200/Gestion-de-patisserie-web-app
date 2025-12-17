package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.ProductStockDto;
import com.DK_Soft.Stock_management.dto.RawMaterialStockDto;
import com.DK_Soft.Stock_management.service.StockService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("stocks")
@RequiredArgsConstructor
@Tag(name = "Stock")
@PreAuthorize("hasRole('ADMIN')")
public class StockController {

    private final StockService stockService;

    // Raw Material Stock Endpoints
    @GetMapping("/raw-materials")
    public ResponseEntity<PageResponse<RawMaterialStockDto>> findAllRawMaterialStocks(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(stockService.findRawMaterialStocksByKeyword(keyword, page, size));
        } else {
            return ResponseEntity.ok(stockService.findAllRawMaterialStocks(page, size));
        }
    }

    @GetMapping("/raw-materials/by-material/{raw-material-id}")
    public ResponseEntity<RawMaterialStockDto> findRawMaterialStockByMaterialId(
            @PathVariable("raw-material-id") Integer rawMaterialId
    ) {
        return ResponseEntity.ok(stockService.findRawMaterialStockByMaterialId(rawMaterialId));
    }

    @GetMapping("/raw-materials/low-stock")
    public ResponseEntity<List<RawMaterialStockDto>> findLowRawMaterialStocks() {
        return ResponseEntity.ok(stockService.findLowRawMaterialStocks());
    }

    @PutMapping("/raw-materials/{stock-id}/minimum")
    public ResponseEntity<RawMaterialStockDto> updateRawMaterialStockMinimum(
            @PathVariable("stock-id") Integer stockId,
            @RequestParam("minimumQuantity") BigDecimal minimumQuantity
    ) {
        return ResponseEntity.ok(stockService.updateRawMaterialStockMinimum(stockId, minimumQuantity));
    }

    // Product Stock Endpoints
    @GetMapping("/products")
    public ResponseEntity<PageResponse<ProductStockDto>> findAllProductStocks(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size
    ) {
        return ResponseEntity.ok(stockService.findAllProductStocks(page, size));
    }

    @GetMapping("/products/by-product/{product-id}")
    public ResponseEntity<ProductStockDto> findProductStockByProductId(
            @PathVariable("product-id") Integer productId
    ) {
        return ResponseEntity.ok(stockService.findProductStockByProductId(productId));
    }

    @GetMapping("/products/low-stock")
    public ResponseEntity<List<ProductStockDto>> findLowProductStocks() {
        return ResponseEntity.ok(stockService.findLowProductStocks());
    }

    @PutMapping("/products/{stock-id}/minimum")
    public ResponseEntity<ProductStockDto> updateProductStockMinimum(
            @PathVariable("stock-id") Integer stockId,
            @RequestParam("minimumQuantity") BigDecimal minimumQuantity
    ) {
        return ResponseEntity.ok(stockService.updateProductStockMinimum(stockId, minimumQuantity));
    }
}
