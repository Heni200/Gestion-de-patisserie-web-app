package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.PurchaseDto;
import com.DK_Soft.Stock_management.entity.Purchase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PurchaseItemMapper.class})
public interface PurchaseMapper {

    @Mapping(source = "supplier.id", target = "supplierId")
    @Mapping(source = "supplier.name", target = "supplierName")
    PurchaseDto toDto(Purchase purchase);

    @Mapping(source = "supplierId", target = "supplier.id")
    @Mapping(target = "purchaseItems", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    Purchase toEntity(PurchaseDto purchaseDto);
}
