package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.ProductStockDto;
import com.DK_Soft.Stock_management.entity.ProductStock;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class ProductStockMapper {

    private final ProductMapper productMapper;

    @Autowired
    public ProductStockMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public ProductStockDto toDto(ProductStock productStock) {
        if (productStock == null) {
            return null;
        }

        return ProductStockDto.builder()
                .id(productStock.getId())
                .product(productMapper.toDto(productStock.getProduct()))
                .quantity(productStock.getQuantity())
                .minimumQuantity(productStock.getMinimumQuantity())
                .createdDate(productStock.getCreatedDate())
                .lastModifiedDate(productStock.getLastModifiedDate())
                .build();
    }

    public ProductStock toEntity(ProductStockDto productStockDto) {
        if (productStockDto == null) {
            return null;
        }

        return ProductStock.builder()
                .id(productStockDto.getId())
                .product(productMapper.toEntity(productStockDto.getProduct()))
                .quantity(productStockDto.getQuantity())
                .minimumQuantity(productStockDto.getMinimumQuantity())
                .createdDate(productStockDto.getCreatedDate())
                .lastModifiedDate(productStockDto.getLastModifiedDate())
                .build();
    }
}