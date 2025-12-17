package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSaleRequest {
    private Integer customerId;
    private BigDecimal totalAmount;
    private List<CreateSaleItemRequest> saleItems;
}
