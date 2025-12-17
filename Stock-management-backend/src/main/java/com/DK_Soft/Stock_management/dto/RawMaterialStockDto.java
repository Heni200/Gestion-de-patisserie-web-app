package com.DK_Soft.Stock_management.dto;

import jakarta.validation.constraints.DecimalMin;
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
public class RawMaterialStockDto {

    private Integer id;

    @NotNull(message = "La matière première est obligatoire")
    private Integer rawMaterialId;

    private String rawMaterialName;

    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.0", message = "La quantité doit être positive ou nulle")
    private BigDecimal quantity;

    @NotNull(message = "La quantité minimale est obligatoire")
    @DecimalMin(value = "0.0", message = "La quantité minimale doit être positive ou nulle")
    private BigDecimal minimumQuantity;

    private String unit;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
