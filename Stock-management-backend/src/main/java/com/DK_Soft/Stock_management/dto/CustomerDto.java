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
public class CustomerDto {

    private Integer id;

    @NotEmpty(message = "Le nom du client est obligatoire")
    @NotNull(message = "Le nom du client est obligatoire")
    private String name;

    private String phone;
    private String address;
    private String city;
    private Double balance;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}
