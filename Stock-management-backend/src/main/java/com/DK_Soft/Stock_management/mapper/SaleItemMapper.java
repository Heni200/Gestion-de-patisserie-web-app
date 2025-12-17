package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.SaleItemDto;
import com.DK_Soft.Stock_management.entity.SaleItem;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class SaleItemMapper {

    private final ProductMapper productMapper;

    @Autowired
    public SaleItemMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public SaleItemDto toDto(SaleItem saleItem) {
        if (saleItem == null) {
            return null;
        }

        return SaleItemDto.builder()
                .id(saleItem.getId())
                .product(productMapper.toDto(saleItem.getProduct()))
                .quantity(saleItem.getQuantity())
                .unitPrice(saleItem.getUnitPrice())
                .totalPrice(saleItem.getTotalPrice())
                .createdDate(saleItem.getCreatedDate())
                .lastModifiedDate(saleItem.getLastModifiedDate())
                .build();
    }

    public SaleItem toEntity(SaleItemDto saleItemDto) {
        if (saleItemDto == null) {
            return null;
        }

        return SaleItem.builder()
                .id(saleItemDto.getId())
                .product(productMapper.toEntity(saleItemDto.getProduct()))
                .quantity(saleItemDto.getQuantity())
                .unitPrice(saleItemDto.getUnitPrice())
                .totalPrice(saleItemDto.getTotalPrice())
                .createdDate(saleItemDto.getCreatedDate())
                .lastModifiedDate(saleItemDto.getLastModifiedDate())
                .build();
    }
}