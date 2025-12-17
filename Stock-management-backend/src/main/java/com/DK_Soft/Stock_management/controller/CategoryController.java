package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.CategoryDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("categories")
@RequiredArgsConstructor
@Tag(name = "Category")
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryDto> saveCategory(
            @Valid @RequestBody CategoryDto categoryDto
    ) {
        return ResponseEntity.ok(categoryService.save(categoryDto));
    }

    @GetMapping("/{category-id}")
    public ResponseEntity<CategoryDto> findCategoryById(
            @PathVariable("category-id") Integer categoryId
    ) {
        return ResponseEntity.ok(categoryService.findById(categoryId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<CategoryDto>> findAllCategories(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(categoryService.findByKeyword(keyword, page, size));
        }
        return ResponseEntity.ok(categoryService.findAllCategories(page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<CategoryDto>> findAllCategoriesWithoutPagination() {
        return ResponseEntity.ok(categoryService.findAll());
    }

    @PutMapping("/{category-id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable("category-id") Integer categoryId,
            @Valid @RequestBody CategoryDto categoryDto
    ) {
        categoryDto.setId(categoryId);
        return ResponseEntity.ok(categoryService.update(categoryDto));
    }

    @DeleteMapping("/{category-id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable("category-id") Integer categoryId
    ) {
        categoryService.delete(categoryId);
        return ResponseEntity.noContent().build();
    }
}
