package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.SupplierDto;
import com.DK_Soft.Stock_management.entity.Supplier;
import com.DK_Soft.Stock_management.mapper.SupplierMapper;
import com.DK_Soft.Stock_management.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    public SupplierDto save(SupplierDto supplierDto) {
        Supplier supplier = supplierMapper.toEntity(supplierDto);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return supplierMapper.toDto(savedSupplier);
    }

    public SupplierDto findById(Integer id) {
        return supplierRepository.findById(id)
                .map(supplierMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Fournisseur non trouvé avec l'ID: " + id));
    }

    public PageResponse<SupplierDto> findAllSuppliers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Supplier> suppliers = supplierRepository.findAll(pageable);
        List<SupplierDto> supplierDtos = suppliers.stream()
                .map(supplierMapper::toDto)
                .toList();

        return PageResponse.<SupplierDto>builder()
                .content(supplierDtos)
                .number(suppliers.getNumber())
                .size(suppliers.getSize())
                .totalElements(suppliers.getTotalElements())
                .totalPages(suppliers.getTotalPages())
                .first(suppliers.isFirst())
                .last(suppliers.isLast())
                .build();
    }

    public PageResponse<SupplierDto> findSuppliersByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Supplier> suppliers = supplierRepository.findByKeyword(keyword, pageable);
        List<SupplierDto> supplierDtos = suppliers.stream()
                .map(supplierMapper::toDto)
                .toList();

        return PageResponse.<SupplierDto>builder()
                .content(supplierDtos)
                .number(suppliers.getNumber())
                .size(suppliers.getSize())
                .totalElements(suppliers.getTotalElements())
                .totalPages(suppliers.getTotalPages())
                .first(suppliers.isFirst())
                .last(suppliers.isLast())
                .build();
    }

    public SupplierDto update(SupplierDto supplierDto) {
        Supplier existingSupplier = supplierRepository.findById(supplierDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Fournisseur non trouvé avec l'ID: " + supplierDto.getId()));

        existingSupplier.setName(supplierDto.getName());
        existingSupplier.setPhone(supplierDto.getPhone());
        existingSupplier.setAddress(supplierDto.getAddress());
        existingSupplier.setCity(supplierDto.getCity());

        Supplier updatedSupplier = supplierRepository.save(existingSupplier);
        return supplierMapper.toDto(updatedSupplier);
    }

    public void delete(Integer id) {
        if (!supplierRepository.existsById(id)) {
            throw new IllegalArgumentException("Fournisseur non trouvé avec l'ID: " + id);
        }
        supplierRepository.deleteById(id);
    }

    public List<SupplierDto> findAll() {
        return supplierRepository.findAll()
                .stream()
                .map(supplierMapper::toDto)
                .toList();
    }

    public Page<SupplierDto> findAll(Pageable pageable) {
        return supplierRepository.findAll(pageable).map(supplierMapper::toDto);
    }

    public Page<SupplierDto> searchSuppliers(String search, Pageable pageable) {
        return supplierRepository.findByKeyword(search, pageable).map(supplierMapper::toDto);
    }

    public Double getTotalBalance() {
        List<Supplier> suppliers = supplierRepository.findAll();
        return suppliers.stream()
                .mapToDouble(Supplier::getBalance)
                .sum();
    }
}
