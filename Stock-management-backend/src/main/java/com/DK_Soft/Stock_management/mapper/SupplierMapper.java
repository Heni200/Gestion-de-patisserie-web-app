package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.SupplierDto;
import com.DK_Soft.Stock_management.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SupplierMapper {

    SupplierDto toDto(Supplier supplier);

    @Mapping(target = "purchases", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    Supplier toEntity(SupplierDto supplierDto);
}
