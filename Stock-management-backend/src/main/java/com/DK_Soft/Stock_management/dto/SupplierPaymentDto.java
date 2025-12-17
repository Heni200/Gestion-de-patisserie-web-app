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
public class SupplierPaymentDto {
    private Integer id;
    private Integer supplierId;
    private String supplierName;
    private Double amount;
    private LocalDate paymentDate;
    private String notes;
}

