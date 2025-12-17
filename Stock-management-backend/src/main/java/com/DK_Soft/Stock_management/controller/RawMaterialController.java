package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.RawMaterialDto;
import com.DK_Soft.Stock_management.service.RawMaterialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("raw-materials")
@RequiredArgsConstructor
@Tag(name = "Raw Material")
@PreAuthorize("hasRole('ADMIN')")
public class RawMaterialController {

    private final RawMaterialService rawMaterialService;

    @PostMapping
    public ResponseEntity<RawMaterialDto> saveRawMaterial(
            @Valid @RequestBody RawMaterialDto rawMaterialDto
    ) {
        return ResponseEntity.ok(rawMaterialService.save(rawMaterialDto));
    }

    @GetMapping("/{raw-material-id}")
    public ResponseEntity<RawMaterialDto> findRawMaterialById(
            @PathVariable("raw-material-id") Integer rawMaterialId
    ) {
        return ResponseEntity.ok(rawMaterialService.findById(rawMaterialId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<RawMaterialDto>> findAllRawMaterials(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(rawMaterialService.findByKeyword(keyword, page, size));
        }
        return ResponseEntity.ok(rawMaterialService.findAllRawMaterials(page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<RawMaterialDto>> findAllRawMaterialsWithoutPagination() {
        return ResponseEntity.ok(rawMaterialService.findAll());
    }

    @PutMapping("/{raw-material-id}")
    public ResponseEntity<RawMaterialDto> updateRawMaterial(
            @PathVariable("raw-material-id") Integer rawMaterialId,
            @Valid @RequestBody RawMaterialDto rawMaterialDto
    ) {
        rawMaterialDto.setId(rawMaterialId);
        return ResponseEntity.ok(rawMaterialService.update(rawMaterialDto));
    }

    @DeleteMapping("/{raw-material-id}")
    public ResponseEntity<Void> deleteRawMaterial(
            @PathVariable("raw-material-id") Integer rawMaterialId
    ) {
        rawMaterialService.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
