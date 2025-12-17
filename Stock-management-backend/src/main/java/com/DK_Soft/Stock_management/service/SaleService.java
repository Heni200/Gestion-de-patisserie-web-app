package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.*;
import com.DK_Soft.Stock_management.entity.*;
import com.DK_Soft.Stock_management.mapper.SaleMapper;
import com.DK_Soft.Stock_management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductStockRepository productStockRepository;
    private final SaleMapper saleMapper;

    public PageResponse<SaleDto> getAllSales(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Sale> sales;

        if (keyword != null && !keyword.trim().isEmpty()) {
            sales = saleRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            sales = saleRepository.findAll(pageable);
        }

        List<SaleDto> saleDtos = sales.getContent().stream()
                .map(saleMapper::toDto)
                .toList();

        return PageResponse.<SaleDto>builder()
                .content(saleDtos)
                .number(sales.getNumber())
                .size(sales.getSize())
                .totalElements(sales.getTotalElements())
                .totalPages(sales.getTotalPages())
                .first(sales.isFirst())
                .last(sales.isLast())
                .build();
    }

    public SaleDto getSaleById(Integer id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found with id: " + id));
        return saleMapper.toDto(sale);
    }

    public SaleDto createSale(CreateSaleRequest request) {
        // Validate customer exists
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + request.getCustomerId()));

        // Generate unique sale number
        String saleNumber = "SALE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create sale
        Sale sale = Sale.builder()
                .saleNumber(saleNumber)
                .customer(customer)
                .totalAmount(request.getTotalAmount())
                .paid(false)
                .build();

        Sale savedSale = saleRepository.save(sale);

        // Update customer balance
        customer.setBalance(customer.getBalance() + request.getTotalAmount().doubleValue());
        customerRepository.save(customer);

        // Create sale items and update product stock
        for (CreateSaleItemRequest itemRequest : request.getSaleItems()) {
            // Validate product exists
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + itemRequest.getProductId()));

            // Create sale item
            SaleItem saleItem = SaleItem.builder()
                    .sale(savedSale)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(itemRequest.getUnitPrice())
                    .totalPrice(itemRequest.getTotalPrice())
                    .build();

            saleItemRepository.save(saleItem);

            // Update product stock (deduct sold quantity)
            updateProductStock(product.getId(), itemRequest.getQuantity().negate());
        }

        return saleMapper.toDto(savedSale);
    }

    public SaleDto updateSale(Integer id, CreateSaleRequest request) {
        Sale existingSale = saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found with id: " + id));

        // Get old customer and old total amount for balance adjustment
        Customer oldCustomer = existingSale.getCustomer();
        BigDecimal oldTotalAmount = existingSale.getTotalAmount();

        // Validate new customer exists
        Customer newCustomer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + request.getCustomerId()));

        // STEP 1: Restore stock from old sale items BEFORE deleting them
        List<SaleItem> oldItems = saleItemRepository.findBySaleId(id);
        for (SaleItem oldItem : oldItems) {
            // Restore stock (add back the sold quantity)
            updateProductStock(oldItem.getProduct().getId(), oldItem.getQuantity());
        }

        // STEP 2: Update customer balances
        // Remove old amount from old customer's balance
        oldCustomer.setBalance(oldCustomer.getBalance() - oldTotalAmount.doubleValue());
        customerRepository.save(oldCustomer);

        // Add new amount to new customer's balance (could be same customer)
        newCustomer.setBalance(newCustomer.getBalance() + request.getTotalAmount().doubleValue());
        customerRepository.save(newCustomer);

        // STEP 3: Update sale basic info
        existingSale.setCustomer(newCustomer);
        existingSale.setTotalAmount(request.getTotalAmount());

        // STEP 4: Delete old sale items
        saleItemRepository.deleteBySaleId(id);

        // STEP 5: Create new sale items and deduct from stock
        for (CreateSaleItemRequest itemRequest : request.getSaleItems()) {
            // Validate product exists
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + itemRequest.getProductId()));

            // Create sale item
            SaleItem saleItem = SaleItem.builder()
                    .sale(existingSale)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(itemRequest.getUnitPrice())
                    .totalPrice(itemRequest.getTotalPrice())
                    .build();

            saleItemRepository.save(saleItem);

            // Deduct new quantity from stock
            updateProductStock(product.getId(), itemRequest.getQuantity().negate());
        }

        Sale updatedSale = saleRepository.save(existingSale);
        return saleMapper.toDto(updatedSale);
    }

    public void deleteSale(Integer id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found with id: " + id));

        // STEP 1: Restore stock from sale items
        List<SaleItem> saleItems = saleItemRepository.findBySaleId(id);
        for (SaleItem item : saleItems) {
            // Restore stock (add back the sold quantity)
            updateProductStock(item.getProduct().getId(), item.getQuantity());
        }

        // STEP 2: Update customer balance (remove the sale amount)
        Customer customer = sale.getCustomer();
        customer.setBalance(customer.getBalance() - sale.getTotalAmount().doubleValue());
        customerRepository.save(customer);

        // STEP 3: Delete the sale (cascade will delete sale items)
        saleRepository.deleteById(id);
    }

    private void updateProductStock(Integer productId, BigDecimal quantityChange) {
        ProductStock existingStock = productStockRepository.findByProductId(productId);
        
        if (existingStock != null) {
            BigDecimal newQuantity = existingStock.getQuantity().add(quantityChange);
            if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Insufficient stock for product with id: " + productId);
            }
            existingStock.setQuantity(newQuantity);
            productStockRepository.save(existingStock);
        } else {
            // Create new stock entry if it doesn't exist
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + productId));
            
            ProductStock newStock = ProductStock.builder()
                    .product(product)
                    .quantity(quantityChange)
                    .minimumQuantity(BigDecimal.ZERO)
                    .build();
            productStockRepository.save(newStock);
        }
    }
}