package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.CustomerDto;
import com.DK_Soft.Stock_management.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerDto toDto(Customer customer);

    @Mapping(target = "sales", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    Customer toEntity(CustomerDto customerDto);
}
