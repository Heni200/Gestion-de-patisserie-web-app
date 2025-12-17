package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleDto {
    private Integer id;
    private String saleNumber;
    private CustomerDto customer;
    private BigDecimal totalAmount;
    private Boolean paid;
    private List<SaleItemDto> saleItems;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}