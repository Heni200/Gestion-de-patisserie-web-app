package com.DK_Soft.Stock_management.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class RawMaterialDto {

    private Integer id;

    @NotEmpty(message = "Le nom de la matière première est obligatoire")
    @NotNull(message = "Le nom de la matière première est obligatoire")
    private String name;

    private String description;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix unitaire doit être positif")
    private BigDecimal unitPrice;

    private String unit;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
