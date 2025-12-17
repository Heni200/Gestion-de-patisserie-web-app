package com.DK_Soft.Stock_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductionEntryDto {

    private Long id;
    private Integer productId;
    private String productName;
    private Integer quantity;
    private String notes;
    private LocalDateTime productionDate;
    private LocalDateTime createdDate;
    private String createdBy;
    private List<RawMaterialUsedDto> rawMaterialsUsed;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RawMaterialUsedDto {
        private Integer rawMaterialId;
        private String rawMaterialName;
        private BigDecimal quantityUsed;
        private String unit;
    }
}
