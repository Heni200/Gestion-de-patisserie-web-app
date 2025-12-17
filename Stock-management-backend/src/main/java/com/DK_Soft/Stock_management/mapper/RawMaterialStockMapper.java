package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.RawMaterialStockDto;
import com.DK_Soft.Stock_management.entity.RawMaterialStock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RawMaterialStockMapper {

    @Mapping(source = "rawMaterial.id", target = "rawMaterialId")
    @Mapping(source = "rawMaterial.name", target = "rawMaterialName")
    @Mapping(source = "rawMaterial.unit", target = "unit")
    RawMaterialStockDto toDto(RawMaterialStock rawMaterialStock);

    @Mapping(source = "rawMaterialId", target = "rawMaterial.id")
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    RawMaterialStock toEntity(RawMaterialStockDto rawMaterialStockDto);
}
