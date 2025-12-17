package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.RawMaterialDto;
import com.DK_Soft.Stock_management.entity.RawMaterial;
import com.DK_Soft.Stock_management.entity.RawMaterialStock;
import com.DK_Soft.Stock_management.mapper.RawMaterialMapper;
import com.DK_Soft.Stock_management.repository.RawMaterialRepository;
import com.DK_Soft.Stock_management.repository.RawMaterialStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RawMaterialService {

    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialStockRepository rawMaterialStockRepository;
    private final RawMaterialMapper rawMaterialMapper;

    public RawMaterialDto save(RawMaterialDto rawMaterialDto) {
        if (rawMaterialDto.getId() == null && rawMaterialRepository.findByName(rawMaterialDto.getName()).isPresent()) {
            throw new IllegalArgumentException("Une matière première avec ce nom existe déjà");
        }

        RawMaterial rawMaterial = rawMaterialMapper.toEntity(rawMaterialDto);
        RawMaterial savedRawMaterial = rawMaterialRepository.save(rawMaterial);

        // Créer un stock initial avec quantité 0
        if (rawMaterialDto.getId() == null) {
            RawMaterialStock stock = RawMaterialStock.builder()
                    .rawMaterial(savedRawMaterial)
                    .quantity(BigDecimal.ZERO)
                    .minimumQuantity(BigDecimal.valueOf(10)) // Valeur par défaut
                    .build();
            rawMaterialStockRepository.save(stock);
        }

        return rawMaterialMapper.toDto(savedRawMaterial);
    }

    public RawMaterialDto findById(Integer id) {
        return rawMaterialRepository.findById(id)
                .map(rawMaterialMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée avec l'ID: " + id));
    }

    public PageResponse<RawMaterialDto> findAllRawMaterials(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<RawMaterial> rawMaterials = rawMaterialRepository.findAll(pageable);
        List<RawMaterialDto> rawMaterialDtos = rawMaterials.stream()
                .map(rawMaterialMapper::toDto)
                .toList();

        return PageResponse.<RawMaterialDto>builder()
                .content(rawMaterialDtos)
                .number(rawMaterials.getNumber())
                .size(rawMaterials.getSize())
                .totalElements(rawMaterials.getTotalElements())
                .totalPages(rawMaterials.getTotalPages())
                .first(rawMaterials.isFirst())
                .last(rawMaterials.isLast())
                .build();
    }

    public RawMaterialDto update(RawMaterialDto rawMaterialDto) {
        RawMaterial existingRawMaterial = rawMaterialRepository.findById(rawMaterialDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée avec l'ID: " + rawMaterialDto.getId()));

        rawMaterialRepository.findByName(rawMaterialDto.getName())
                .ifPresent(rawMaterial -> {
                    if (!rawMaterial.getId().equals(rawMaterialDto.getId())) {
                        throw new IllegalArgumentException("Une matière première avec ce nom existe déjà");
                    }
                });

        existingRawMaterial.setName(rawMaterialDto.getName());
        existingRawMaterial.setDescription(rawMaterialDto.getDescription());
        existingRawMaterial.setUnitPrice(rawMaterialDto.getUnitPrice());
        existingRawMaterial.setUnit(rawMaterialDto.getUnit());

        RawMaterial updatedRawMaterial = rawMaterialRepository.save(existingRawMaterial);
        return rawMaterialMapper.toDto(updatedRawMaterial);
    }

    public void delete(Integer id) {
        if (!rawMaterialRepository.existsById(id)) {
            throw new IllegalArgumentException("Matière première non trouvée avec l'ID: " + id);
        }
        rawMaterialRepository.deleteById(id);
    }

    public PageResponse<RawMaterialDto> findByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<RawMaterial> rawMaterials = rawMaterialRepository.findByKeyword(keyword, pageable);
        List<RawMaterialDto> rawMaterialDtos = rawMaterials.stream()
                .map(rawMaterialMapper::toDto)
                .toList();

        return PageResponse.<RawMaterialDto>builder()
                .content(rawMaterialDtos)
                .number(rawMaterials.getNumber())
                .size(rawMaterials.getSize())
                .totalElements(rawMaterials.getTotalElements())
                .totalPages(rawMaterials.getTotalPages())
                .first(rawMaterials.isFirst())
                .last(rawMaterials.isLast())
                .build();
    }

    public List<RawMaterialDto> findAll() {
        return rawMaterialRepository.findAll()
                .stream()
                .map(rawMaterialMapper::toDto)
                .toList();
    }
}
