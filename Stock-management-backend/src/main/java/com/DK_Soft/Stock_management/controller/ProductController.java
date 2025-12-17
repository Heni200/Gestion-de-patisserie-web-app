package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.BestSellingProductDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.ProductDto;
import com.DK_Soft.Stock_management.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("products")
@RequiredArgsConstructor
@Tag(name = "Product")
@PreAuthorize("hasRole('ADMIN')")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDto> saveProduct(
            @Valid @RequestBody ProductDto productDto
    ) {
        return ResponseEntity.ok(productService.save(productDto));
    }

    @GetMapping("/{product-id}")
    public ResponseEntity<ProductDto> findProductById(
            @PathVariable("product-id") Integer productId
    ) {
        return ResponseEntity.ok(productService.findById(productId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductDto>> findAllProducts(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "categoryId", required = false) Integer categoryId
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(productService.findByKeyword(keyword, page, size));
        } else if (categoryId != null) {
            return ResponseEntity.ok(productService.findByCategoryWithPagination(categoryId, page, size));
        } else {
            return ResponseEntity.ok(productService.findAllProducts(page, size));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<ProductDto>> findAllProductsWithoutPagination() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/by-category/{category-id}")
    public ResponseEntity<List<ProductDto>> findProductsByCategory(
            @PathVariable("category-id") Integer categoryId
    ) {
        return ResponseEntity.ok(productService.findByCategory(categoryId));
    }

    @GetMapping("/best-selling")
    public ResponseEntity<List<BestSellingProductDto>> getBestSellingProductsByMonth(
            @RequestParam(name = "month") int month,
            @RequestParam(name = "year") int year
    ) {
        return ResponseEntity.ok(productService.getBestSellingProductsByMonth(month, year));
    }

    @PutMapping("/{product-id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable("product-id") Integer productId,
            @Valid @RequestBody ProductDto productDto
    ) {
        productDto.setId(productId);
        return ResponseEntity.ok(productService.update(productDto));
    }

    @DeleteMapping("/{product-id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable("product-id") Integer productId
    ) {
        productService.delete(productId);
        return ResponseEntity.noContent().build();
    }
}
