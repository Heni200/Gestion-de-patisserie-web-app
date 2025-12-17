package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.CategoryDto;
import com.DK_Soft.Stock_management.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toDto(Category category);

    @Mapping(target = "products", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    Category toEntity(CategoryDto categoryDto);
}
