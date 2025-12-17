package com.DK_Soft.Stock_management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class PurchaseDto {

    private Integer id;
    private String purchaseNumber;

    @NotNull(message = "Le fournisseur est obligatoire")
    private Integer supplierId;

    private String supplierName;
    private BigDecimal totalAmount;
    private Boolean paid;

    @NotEmpty(message = "Les articles d'achat sont obligatoires")
    @Valid
    private List<PurchaseItemDto> purchaseItems;

    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
