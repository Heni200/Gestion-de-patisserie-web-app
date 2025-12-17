package com.DK_Soft.Stock_management.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {

    private Integer id;

    @NotEmpty(message = "Le nom de la catégorie est obligatoire")
    @NotNull(message = "Le nom de la catégorie est obligatoire")
    private String name;

    private String description;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
