package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.SupplierDto;
import com.DK_Soft.Stock_management.service.SupplierService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("suppliers")
@RequiredArgsConstructor
@Tag(name = "Supplier")
@PreAuthorize("hasRole('ADMIN')")
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SupplierDto> saveSupplier(
            @Valid @RequestBody SupplierDto supplierDto
    ) {
        return ResponseEntity.ok(supplierService.save(supplierDto));
    }

    @GetMapping("/{supplier-id}")
    public ResponseEntity<SupplierDto> findSupplierById(
            @PathVariable("supplier-id") Integer supplierId
    ) {
        return ResponseEntity.ok(supplierService.findById(supplierId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<SupplierDto>> findAllSuppliers(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(supplierService.findSuppliersByKeyword(keyword, page, size));
        }
        return ResponseEntity.ok(supplierService.findAllSuppliers(page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<SupplierDto>> findAllSuppliersWithoutPagination() {
        return ResponseEntity.ok(supplierService.findAll());
    }

    @PutMapping("/{supplier-id}")
    public ResponseEntity<SupplierDto> updateSupplier(
            @PathVariable("supplier-id") Integer supplierId,
            @Valid @RequestBody SupplierDto supplierDto
    ) {
        supplierDto.setId(supplierId);
        return ResponseEntity.ok(supplierService.update(supplierDto));
    }

    @DeleteMapping("/{supplier-id}")
    public ResponseEntity<Void> deleteSupplier(
            @PathVariable("supplier-id") Integer supplierId
    ) {
        supplierService.delete(supplierId);
        return ResponseEntity.noContent().build();
    }
}
