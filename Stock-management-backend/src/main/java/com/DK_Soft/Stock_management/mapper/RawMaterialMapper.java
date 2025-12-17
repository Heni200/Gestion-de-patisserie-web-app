package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.RawMaterialDto;
import com.DK_Soft.Stock_management.entity.RawMaterial;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RawMaterialMapper {

    RawMaterialDto toDto(RawMaterial rawMaterial);

    @Mapping(target = "purchaseItems", ignore = true)
    @Mapping(target = "stocks", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    RawMaterial toEntity(RawMaterialDto rawMaterialDto);
}
