package com.DK_Soft.Stock_management.mapper;

import com.DK_Soft.Stock_management.dto.SaleDto;
import com.DK_Soft.Stock_management.dto.SaleItemDto;
import com.DK_Soft.Stock_management.entity.Sale;
import com.DK_Soft.Stock_management.entity.SaleItem;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SaleMapper {

    private final SaleItemMapper saleItemMapper;
    private final CustomerMapper customerMapper;

    @Autowired
    public SaleMapper(SaleItemMapper saleItemMapper, CustomerMapper customerMapper) {
        this.saleItemMapper = saleItemMapper;
        this.customerMapper = customerMapper;
    }

    public SaleDto toDto(Sale sale) {
        if (sale == null) {
            return null;
        }

        List<SaleItemDto> saleItemDtos = null;
        if (sale.getSaleItems() != null) {
            saleItemDtos = sale.getSaleItems().stream()
                    .map(saleItemMapper::toDto)
                    .collect(Collectors.toList());
        }

        return SaleDto.builder()
                .id(sale.getId())
                .saleNumber(sale.getSaleNumber())
                .customer(customerMapper.toDto(sale.getCustomer()))
                .totalAmount(sale.getTotalAmount())
                .paid(sale.getPaid())
                .saleItems(saleItemDtos)
                .createdDate(sale.getCreatedDate())
                .lastModifiedDate(sale.getLastModifiedDate())
                .build();
    }

    public Sale toEntity(SaleDto saleDto) {
        if (saleDto == null) {
            return null;
        }

        return Sale.builder()
                .id(saleDto.getId())
                .saleNumber(saleDto.getSaleNumber())
                .customer(customerMapper.toEntity(saleDto.getCustomer()))
                .totalAmount(saleDto.getTotalAmount())
                .paid(saleDto.getPaid())
                .createdDate(saleDto.getCreatedDate())
                .lastModifiedDate(saleDto.getLastModifiedDate())
                .build();
    }
}