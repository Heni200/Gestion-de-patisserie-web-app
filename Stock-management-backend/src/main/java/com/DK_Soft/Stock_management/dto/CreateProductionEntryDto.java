package com.DK_Soft.Stock_management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductionEntryDto {

    @NotNull(message = "L'ID du produit est obligatoire")
    private Integer productId;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être supérieure à 0")
    private Integer quantity;

    @Size(max = 500, message = "Les notes ne doivent pas dépasser 500 caractères")
    private String notes;

    private LocalDateTime productionDate;

    @Valid
    private List<RawMaterialUsedDto> rawMaterialsUsed;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RawMaterialUsedDto {
        @NotNull(message = "L'ID de la matière première est obligatoire")
        private Integer rawMaterialId;

        @NotNull(message = "La quantité utilisée est obligatoire")
        @DecimalMin(value = "0.01", message = "La quantité utilisée doit être supérieure à 0")
        private BigDecimal quantityUsed;
    }
}
