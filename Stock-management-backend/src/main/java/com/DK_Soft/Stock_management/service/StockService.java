package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.ProductStockDto;
import com.DK_Soft.Stock_management.dto.RawMaterialStockDto;
import com.DK_Soft.Stock_management.entity.ProductStock;
import com.DK_Soft.Stock_management.entity.RawMaterialStock;
import com.DK_Soft.Stock_management.mapper.ProductStockMapper;
import com.DK_Soft.Stock_management.mapper.RawMaterialStockMapper;
import com.DK_Soft.Stock_management.repository.ProductStockRepository;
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
public class StockService {

    private final RawMaterialStockRepository rawMaterialStockRepository;
    private final ProductStockRepository productStockRepository;
    private final RawMaterialStockMapper rawMaterialStockMapper;
    private final ProductStockMapper productStockMapper;

    // Raw Material Stock Methods
    public PageResponse<RawMaterialStockDto> findAllRawMaterialStocks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<RawMaterialStock> stocks = rawMaterialStockRepository.findAll(pageable);
        List<RawMaterialStockDto> stockDtos = stocks.stream()
                .map(rawMaterialStockMapper::toDto)
                .toList();

        return PageResponse.<RawMaterialStockDto>builder()
                .content(stockDtos)
                .number(stocks.getNumber())
                .size(stocks.getSize())
                .totalElements(stocks.getTotalElements())
                .totalPages(stocks.getTotalPages())
                .first(stocks.isFirst())
                .last(stocks.isLast())
                .build();
    }

    public RawMaterialStockDto findRawMaterialStockByMaterialId(Integer rawMaterialId) {
        return rawMaterialStockRepository.findByRawMaterialId(rawMaterialId)
                .map(rawMaterialStockMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Stock non trouvé pour la matière première ID: " + rawMaterialId));
    }

    public void updateRawMaterialStock(Integer rawMaterialId, BigDecimal quantity) {
        RawMaterialStock stock = rawMaterialStockRepository.findByRawMaterialId(rawMaterialId)
                .orElseThrow(() -> new IllegalArgumentException("Stock non trouvé pour la matière première ID: " + rawMaterialId));
        
        stock.setQuantity(stock.getQuantity().add(quantity));
        rawMaterialStockRepository.save(stock);
    }

    public void reduceRawMaterialStock(Integer rawMaterialId, BigDecimal quantity) {
        RawMaterialStock stock = rawMaterialStockRepository.findByRawMaterialId(rawMaterialId)
                .orElseThrow(() -> new IllegalArgumentException("Stock non trouvé pour la matière première ID: " + rawMaterialId));
        
        if (stock.getQuantity().compareTo(quantity) < 0) {
            throw new IllegalArgumentException("Stock insuffisant pour la matière première");
        }
        
        stock.setQuantity(stock.getQuantity().subtract(quantity));
        rawMaterialStockRepository.save(stock);
    }

    public List<RawMaterialStockDto> findLowRawMaterialStocks() {
        return rawMaterialStockRepository.findLowStockItems()
                .stream()
                .map(rawMaterialStockMapper::toDto)
                .toList();
    }

    // Product Stock Methods
    public PageResponse<ProductStockDto> findAllProductStocks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<ProductStock> stocks = productStockRepository.findAll(pageable);
        List<ProductStockDto> stockDtos = stocks.stream()
                .map(productStockMapper::toDto)
                .toList();

        return PageResponse.<ProductStockDto>builder()
                .content(stockDtos)
                .number(stocks.getNumber())
                .size(stocks.getSize())
                .totalElements(stocks.getTotalElements())
                .totalPages(stocks.getTotalPages())
                .first(stocks.isFirst())
                .last(stocks.isLast())
                .build();
    }

    public ProductStockDto findProductStockByProductId(Integer productId) {
        ProductStock stock = productStockRepository.findByProductId(productId);
        if (stock == null) {
            throw new IllegalArgumentException("Stock non trouvé pour le produit ID: " + productId);
        }
        return productStockMapper.toDto(stock);
    }

    public void updateProductStock(Integer productId, BigDecimal quantity) {
        ProductStock stock = productStockRepository.findByProductId(productId);
        if (stock == null) {
            throw new IllegalArgumentException("Stock non trouvé pour le produit ID: " + productId);
        }
        
        stock.setQuantity(stock.getQuantity().add(quantity));
        productStockRepository.save(stock);
    }

    public void reduceProductStock(Integer productId, BigDecimal quantity) {
        ProductStock stock = productStockRepository.findByProductId(productId);
        if (stock == null) {
            throw new IllegalArgumentException("Stock non trouvé pour le produit ID: " + productId);
        }
        
        if (stock.getQuantity().compareTo(quantity) < 0) {
            throw new IllegalArgumentException("Stock insuffisant pour le produit");
        }
        
        stock.setQuantity(stock.getQuantity().subtract(quantity));
        productStockRepository.save(stock);
    }

    public List<ProductStockDto> findLowProductStocks() {
        return productStockRepository.findLowStockItems()
                .stream()
                .map(productStockMapper::toDto)
                .toList();
    }

    public RawMaterialStockDto updateRawMaterialStockMinimum(Integer stockId, BigDecimal minimumQuantity) {
        RawMaterialStock stock = rawMaterialStockRepository.findById(stockId)
                .orElseThrow(() -> new IllegalArgumentException("Stock non trouvé avec l'ID: " + stockId));
        
        stock.setMinimumQuantity(minimumQuantity);
        RawMaterialStock updatedStock = rawMaterialStockRepository.save(stock);
        return rawMaterialStockMapper.toDto(updatedStock);
    }

    public ProductStockDto updateProductStockMinimum(Integer stockId, BigDecimal minimumQuantity) {
        ProductStock stock = productStockRepository.findById(stockId)
                .orElseThrow(() -> new IllegalArgumentException("Stock non trouvé avec l'ID: " + stockId));
        
        stock.setMinimumQuantity(minimumQuantity);
        ProductStock updatedStock = productStockRepository.save(stock);
        return productStockMapper.toDto(updatedStock);
    }

    public PageResponse<RawMaterialStockDto> findRawMaterialStocksByKeyword(String keyword, int page, int size) {
        System.out.println("Searching raw material stocks with keyword: " + keyword);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<RawMaterialStock> stocks = rawMaterialStockRepository.findByKeyword(keyword, pageable);
        System.out.println("Found " + stocks.getTotalElements() + " raw material stocks");
        List<RawMaterialStockDto> stockDtos = stocks.stream()
                .map(rawMaterialStockMapper::toDto)
                .toList();

        return PageResponse.<RawMaterialStockDto>builder()
                .content(stockDtos)
                .number(stocks.getNumber())
                .size(stocks.getSize())
                .totalElements(stocks.getTotalElements())
                .totalPages(stocks.getTotalPages())
                .first(stocks.isFirst())
                .last(stocks.isLast())
                .build();
    }
}
