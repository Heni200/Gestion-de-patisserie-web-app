package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.PurchaseItemDto;
import com.DK_Soft.Stock_management.entity.PurchaseItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PurchaseItemMapper {

    @Mapping(source = "rawMaterial.id", target = "rawMaterialId")
    @Mapping(source = "rawMaterial.name", target = "rawMaterialName")
    PurchaseItemDto toDto(PurchaseItem purchaseItem);

    @Mapping(source = "rawMaterialId", target = "rawMaterial.id")
    @Mapping(target = "purchase", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    PurchaseItem toEntity(PurchaseItemDto purchaseItemDto);
}
