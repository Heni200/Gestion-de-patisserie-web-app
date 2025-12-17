package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.ProductDto;
import com.DK_Soft.Stock_management.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductDto toDto(Product product);

    @Mapping(source = "categoryId", target = "category.id")
    @Mapping(target = "saleItems", ignore = true)
    @Mapping(target = "stocks", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    Product toEntity(ProductDto productDto);
}
