package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.BestSellingProductDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.ProductDto;
import com.DK_Soft.Stock_management.entity.Category;
import com.DK_Soft.Stock_management.entity.Product;
import com.DK_Soft.Stock_management.entity.ProductStock;
import com.DK_Soft.Stock_management.mapper.ProductMapper;
import com.DK_Soft.Stock_management.repository.CategoryRepository;
import com.DK_Soft.Stock_management.repository.ProductRepository;
import com.DK_Soft.Stock_management.repository.ProductStockRepository;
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
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductStockRepository productStockRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductDto save(ProductDto productDto) {
        if (productDto.getId() == null && productRepository.findByName(productDto.getName()).isPresent()) {
            throw new IllegalArgumentException("Un produit avec ce nom existe déjà");
        }

        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée avec l'ID: " + productDto.getCategoryId()));

        Product product = productMapper.toEntity(productDto);
        product.setCategory(category);
        Product savedProduct = productRepository.save(product);

        // Créer un stock initial avec quantité 0
        if (productDto.getId() == null) {
            ProductStock stock = ProductStock.builder()
                    .product(savedProduct)
                    .quantity(BigDecimal.ZERO)
                    .minimumQuantity(BigDecimal.valueOf(5)) // Valeur par défaut
                    .build();
            productStockRepository.save(stock);
        }

        return productMapper.toDto(savedProduct);
    }

    public ProductDto findById(Integer id) {
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + id));
    }

    public PageResponse<ProductDto> findAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> products = productRepository.findAll(pageable);
        List<ProductDto> productDtos = products.stream()
                .map(productMapper::toDto)
                .toList();

        return PageResponse.<ProductDto>builder()
                .content(productDtos)
                .number(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();
    }

    public ProductDto update(ProductDto productDto) {
        Product existingProduct = productRepository.findById(productDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'ID: " + productDto.getId()));

        productRepository.findByName(productDto.getName())
                .ifPresent(product -> {
                    if (!product.getId().equals(productDto.getId())) {
                        throw new IllegalArgumentException("Un produit avec ce nom existe déjà");
                    }
                });

        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée avec l'ID: " + productDto.getCategoryId()));

        existingProduct.setName(productDto.getName());
        existingProduct.setDescription(productDto.getDescription());
        existingProduct.setPrice(productDto.getPrice());
        existingProduct.setCategory(category);

        Product updatedProduct = productRepository.save(existingProduct);
        return productMapper.toDto(updatedProduct);
    }

    public void delete(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Produit non trouvé avec l'ID: " + id);
        }
        productRepository.deleteById(id);
    }

    public List<ProductDto> findAll() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    public List<BestSellingProductDto> getBestSellingProductsByMonth(int month, int year) {
        List<Object[]> results = productRepository.findBestSellingProductsByMonth(month, year);
        return results.stream()
                .map(result -> {
                    Product product = (Product) result[0];
                    BigDecimal totalSold = (BigDecimal) result[1];
                    return BestSellingProductDto.builder()
                            .productId(product.getId())
                            .productName(product.getName())
                            .categoryName(product.getCategory().getName())
                            .totalQuantitySold(totalSold)
                            .totalRevenue(totalSold.multiply(product.getPrice()))
                            .month(month)
                            .year(year)
                            .build();
                })
                .toList();
    }

    public List<ProductDto> findByCategory(Integer categoryId) {
        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    public PageResponse<ProductDto> findByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> products = productRepository.findByKeyword(keyword, pageable);
        List<ProductDto> productDtos = products.stream()
                .map(productMapper::toDto)
                .toList();

        return PageResponse.<ProductDto>builder()
                .content(productDtos)
                .number(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();
    }

    public PageResponse<ProductDto> findByCategoryWithPagination(Integer categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        List<ProductDto> productDtos = products.stream()
                .map(productMapper::toDto)
                .toList();

        return PageResponse.<ProductDto>builder()
                .content(productDtos)
                .number(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .first(products.isFirst())
                .last(products.isLast())
                .build();
    }
}
