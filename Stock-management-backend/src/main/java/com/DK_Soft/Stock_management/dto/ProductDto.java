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
public class ProductDto {

    private Integer id;

    @NotEmpty(message = "Le nom du produit est obligatoire")
    @NotNull(message = "Le nom du produit est obligatoire")
    private String name;

    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être positif")
    private BigDecimal price;

    @NotNull(message = "La catégorie est obligatoire")
    private Integer categoryId;

    private String categoryName;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
