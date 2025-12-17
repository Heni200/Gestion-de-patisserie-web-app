package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.RecipeDto;
import com.DK_Soft.Stock_management.entity.Recipe;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface RecipeMapper {
    
    RecipeMapper INSTANCE = Mappers.getMapper(RecipeMapper.class);
    
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "rawMaterialId", source = "rawMaterial.id")
    @Mapping(target = "rawMaterialName", source = "rawMaterial.name")
    RecipeDto toDto(Recipe recipe);
    
    @Mapping(target = "product.id", source = "productId")
    @Mapping(target = "product.name", ignore = true)
    @Mapping(target = "product.description", ignore = true)
    @Mapping(target = "product.price", ignore = true)
    @Mapping(target = "product.category", ignore = true)
    @Mapping(target = "product.saleItems", ignore = true)
    @Mapping(target = "product.stocks", ignore = true)
    @Mapping(target = "product.createdDate", ignore = true)
    @Mapping(target = "product.lastModifiedDate", ignore = true)
    @Mapping(target = "rawMaterial.id", source = "rawMaterialId")
    @Mapping(target = "rawMaterial.name", ignore = true)
    @Mapping(target = "rawMaterial.description", ignore = true)
    @Mapping(target = "rawMaterial.unitPrice", ignore = true)
    @Mapping(target = "rawMaterial.unit", ignore = true)
    @Mapping(target = "rawMaterial.purchaseItems", ignore = true)
    @Mapping(target = "rawMaterial.stocks", ignore = true)
    @Mapping(target = "rawMaterial.createdDate", ignore = true)
    @Mapping(target = "rawMaterial.lastModifiedDate", ignore = true)
    Recipe toEntity(RecipeDto recipeDto);
}
