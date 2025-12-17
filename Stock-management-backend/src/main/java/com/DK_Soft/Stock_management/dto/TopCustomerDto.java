package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopCustomerDto {

    private Integer customerId;
    private String customerName;
    private String customerEmail;
    private BigDecimal totalAmount;
    private Integer month;
    private Integer year;
}
