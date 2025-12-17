package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPaymentDto {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private Double amount;
    private LocalDate paymentDate;
    private String notes;
}

