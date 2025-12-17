package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.CategoryDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.entity.Category;
import com.DK_Soft.Stock_management.mapper.CategoryMapper;
import com.DK_Soft.Stock_management.repository.CategoryRepository;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryDto save(CategoryDto categoryDto) {
        if (categoryDto.getId() == null && categoryRepository.findByName(categoryDto.getName()).isPresent()) {
            throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà");
        }
        Category category = categoryMapper.toEntity(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDto(savedCategory);
    }

    public CategoryDto findById(Integer id) {
        return categoryRepository.findById(id)
                .map(categoryMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée avec l'ID: " + id));
    }

    public PageResponse<CategoryDto> findAllCategories(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Category> categories = categoryRepository.findAll(pageable);
        List<CategoryDto> categoryDtos = categories.stream()
                .map(categoryMapper::toDto)
                .toList();

        return PageResponse.<CategoryDto>builder()
                .content(categoryDtos)
                .number(categories.getNumber())
                .size(categories.getSize())
                .totalElements(categories.getTotalElements())
                .totalPages(categories.getTotalPages())
                .first(categories.isFirst())
                .last(categories.isLast())
                .build();
    }

    public CategoryDto update(CategoryDto categoryDto) {
        Category existingCategory = categoryRepository.findById(categoryDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée avec l'ID: " + categoryDto.getId()));

        categoryRepository.findByName(categoryDto.getName())
                .ifPresent(category -> {
                    if (!category.getId().equals(categoryDto.getId())) {
                        throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà");
                    }
                });

        existingCategory.setName(categoryDto.getName());
        existingCategory.setDescription(categoryDto.getDescription());

        Category updatedCategory = categoryRepository.save(existingCategory);
        return categoryMapper.toDto(updatedCategory);
    }

    public void delete(Integer id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Catégorie non trouvée avec l'ID: " + id);
        }
        categoryRepository.deleteById(id);
    }

    public PageResponse<CategoryDto> findByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Category> categories = categoryRepository.findByKeyword(keyword, pageable);
        List<CategoryDto> categoryDtos = categories.stream()
                .map(categoryMapper::toDto)
                .toList();

        return PageResponse.<CategoryDto>builder()
                .content(categoryDtos)
                .number(categories.getNumber())
                .size(categories.getSize())
                .totalElements(categories.getTotalElements())
                .totalPages(categories.getTotalPages())
                .first(categories.isFirst())
                .last(categories.isLast())
                .build();
    }

    public List<CategoryDto> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toDto)
                .toList();
    }
}
