package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockDto {
    private Integer id;
    private ProductDto product;
    private BigDecimal quantity;
    private BigDecimal minimumQuantity;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}