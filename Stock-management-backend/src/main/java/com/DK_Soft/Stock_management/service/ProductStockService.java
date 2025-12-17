package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.*;
import com.DK_Soft.Stock_management.entity.*;
import com.DK_Soft.Stock_management.mapper.ProductStockMapper;
import com.DK_Soft.Stock_management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductStockService {

    private final ProductStockRepository productStockRepository;
    private final ProductRepository productRepository;
    private final ProductStockMapper productStockMapper;

    public PageResponse<ProductStockDto> getAllProductStocks(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<ProductStock> productStocks;

        if (keyword != null && !keyword.trim().isEmpty()) {
            productStocks = productStockRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            productStocks = productStockRepository.findAll(pageable);
        }

        return PageResponse.<ProductStockDto>builder()
                .content(productStocks.getContent().stream()
                        .map(productStockMapper::toDto)
                        .toList())
                .number(productStocks.getNumber())
                .size(productStocks.getSize())
                .totalElements(productStocks.getTotalElements())
                .totalPages(productStocks.getTotalPages())
                .first(productStocks.isFirst())
                .last(productStocks.isLast())
                .build();
    }

    public ProductStockDto getProductStockById(Integer id) {
        ProductStock productStock = productStockRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product stock not found with id: " + id));
        return productStockMapper.toDto(productStock);
    }

    public ProductStockDto createProductStock(Integer productId, CreateProductStockRequest request) {
        // Validate product exists
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + productId));

        // Check if stock already exists for this product
        ProductStock existingStock = productStockRepository.findByProductId(productId);
        if (existingStock != null) {
            throw new IllegalArgumentException("Product stock already exists for product with id: " + productId);
        }

        // Create new product stock
        ProductStock productStock = ProductStock.builder()
                .product(product)
                .quantity(request.getQuantity())
                .minimumQuantity(request.getMinimumQuantity())
                .build();

        ProductStock savedProductStock = productStockRepository.save(productStock);
        return productStockMapper.toDto(savedProductStock);
    }

    public ProductStockDto updateProductStock(Integer id, UpdateProductStockRequest request) {
        ProductStock existingStock = productStockRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product stock not found with id: " + id));

        existingStock.setQuantity(request.getQuantity());
        existingStock.setMinimumQuantity(request.getMinimumQuantity());

        ProductStock updatedStock = productStockRepository.save(existingStock);
        return productStockMapper.toDto(updatedStock);
    }

    public void deleteProductStock(Integer id) {
        if (!productStockRepository.existsById(id)) {
            throw new IllegalArgumentException("Product stock not found with id: " + id);
        }
        productStockRepository.deleteById(id);
    }

    public ProductStockDto updateProductStockQuantity(Integer productId, BigDecimal quantityChange) {
        ProductStock existingStock = productStockRepository.findByProductId(productId);
        
        if (existingStock != null) {
            BigDecimal newQuantity = existingStock.getQuantity().add(quantityChange);
            if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Insufficient stock for product with id: " + productId);
            }
            existingStock.setQuantity(newQuantity);
            ProductStock updatedStock = productStockRepository.save(existingStock);
            return productStockMapper.toDto(updatedStock);
        } else {
            // Create new stock entry if it doesn't exist
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + productId));
            
            ProductStock newStock = ProductStock.builder()
                    .product(product)
                    .quantity(quantityChange)
                    .minimumQuantity(BigDecimal.ZERO)
                    .build();
            ProductStock savedStock = productStockRepository.save(newStock);
            return productStockMapper.toDto(savedStock);
        }
    }
}
