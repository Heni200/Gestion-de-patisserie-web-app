package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.PurchaseDto;
import com.DK_Soft.Stock_management.dto.PurchaseItemDto;
import com.DK_Soft.Stock_management.entity.*;
import com.DK_Soft.Stock_management.mapper.PurchaseMapper;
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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final RawMaterialStockRepository rawMaterialStockRepository;
    private final PurchaseMapper purchaseMapper;
    private final StockService stockService;

    public PurchaseDto save(PurchaseDto purchaseDto) {
        Supplier supplier = supplierRepository.findById(purchaseDto.getSupplierId())
                .orElseThrow(() -> new IllegalArgumentException("Fournisseur non trouvé avec l'ID: " + purchaseDto.getSupplierId()));

        Purchase purchase = Purchase.builder()
                .purchaseNumber(generatePurchaseNumber())
                .supplier(supplier)
                .totalAmount(BigDecimal.ZERO)
                .paid(false)
                .build();

        Purchase savedPurchase = purchaseRepository.save(purchase);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseItemDto itemDto : purchaseDto.getPurchaseItems()) {
            RawMaterial rawMaterial = rawMaterialRepository.findById(itemDto.getRawMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée avec l'ID: " + itemDto.getRawMaterialId()));

            BigDecimal itemTotal = itemDto.getQuantity().multiply(itemDto.getUnitPrice());
            
            PurchaseItem purchaseItem = PurchaseItem.builder()
                    .purchase(savedPurchase)
                    .rawMaterial(rawMaterial)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .totalPrice(itemTotal)
                    .build();

            purchaseItemRepository.save(purchaseItem);
            
            // Mettre à jour le stock (créer s'il n'existe pas)
            try {
                stockService.updateRawMaterialStock(rawMaterial.getId(), itemDto.getQuantity());
            } catch (IllegalArgumentException e) {
                // Si le stock n'existe pas, le créer
                RawMaterialStock newStock = RawMaterialStock.builder()
                        .rawMaterial(rawMaterial)
                        .quantity(itemDto.getQuantity())
                        .minimumQuantity(BigDecimal.valueOf(10)) // Valeur par défaut
                        .build();
                rawMaterialStockRepository.save(newStock);
            }
            
            totalAmount = totalAmount.add(itemTotal);
        }

        savedPurchase.setTotalAmount(totalAmount);
        savedPurchase = purchaseRepository.save(savedPurchase);

        // Update supplier balance
        supplier.setBalance(supplier.getBalance() + totalAmount.doubleValue());
        supplierRepository.save(supplier);

        return purchaseMapper.toDto(savedPurchase);
    }

    public PurchaseDto findById(Integer id) {
        return purchaseRepository.findById(id)
                .map(purchaseMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Achat non trouvé avec l'ID: " + id));
    }

    public PageResponse<PurchaseDto> findAllPurchases(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Purchase> purchases = purchaseRepository.findAll(pageable);
        List<PurchaseDto> purchaseDtos = purchases.stream()
                .map(purchaseMapper::toDto)
                .toList();

        return PageResponse.<PurchaseDto>builder()
                .content(purchaseDtos)
                .number(purchases.getNumber())
                .size(purchases.getSize())
                .totalElements(purchases.getTotalElements())
                .totalPages(purchases.getTotalPages())
                .first(purchases.isFirst())
                .last(purchases.isLast())
                .build();
    }

    public List<PurchaseDto> findUnpaidPurchases() {
        return purchaseRepository.findUnpaidPurchases()
                .stream()
                .map(purchaseMapper::toDto)
                .toList();
    }

    public List<PurchaseDto> findPurchasesBySupplier(Integer supplierId) {
        return purchaseRepository.findBySupplierId(supplierId)
                .stream()
                .map(purchaseMapper::toDto)
                .toList();
    }

    public List<PurchaseDto> findPurchasesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return purchaseRepository.findByDateRange(startDate, endDate)
                .stream()
                .map(purchaseMapper::toDto)
                .toList();
    }

    private String generatePurchaseNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ACH-" + timestamp;
    }

    public PurchaseDto update(Integer id, PurchaseDto purchaseDto) {
        Purchase existingPurchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Achat non trouvé avec l'ID: " + id));

        // Get old supplier and old total amount for balance adjustment
        Supplier oldSupplier = existingPurchase.getSupplier();
        BigDecimal oldTotalAmount = existingPurchase.getTotalAmount();

        // Validate new supplier exists
        Supplier newSupplier = supplierRepository.findById(purchaseDto.getSupplierId())
                .orElseThrow(() -> new IllegalArgumentException("Fournisseur non trouvé avec l'ID: " + purchaseDto.getSupplierId()));

        // STEP 1: Restore stock from old purchase items BEFORE deleting them
        List<PurchaseItem> oldItems = purchaseItemRepository.findByPurchaseId(id);
        for (PurchaseItem oldItem : oldItems) {
            // Restore stock (subtract the purchased quantity)
            Optional<RawMaterialStock> stockOpt = rawMaterialStockRepository.findByRawMaterialId(oldItem.getRawMaterial().getId());
            if (stockOpt.isPresent()) {
                RawMaterialStock stock = stockOpt.get();
                stock.setQuantity(stock.getQuantity().subtract(oldItem.getQuantity()));
                rawMaterialStockRepository.save(stock);
            }
        }

        // STEP 2: Update supplier balances
        // Remove old amount from old supplier's balance
        oldSupplier.setBalance(oldSupplier.getBalance() - oldTotalAmount.doubleValue());
        supplierRepository.save(oldSupplier);

        // STEP 3: Delete old purchase items
        purchaseItemRepository.deleteAll(oldItems);

        // STEP 4: Calculate new total and create new purchase items
        BigDecimal newTotalAmount = BigDecimal.ZERO;
        for (PurchaseItemDto itemDto : purchaseDto.getPurchaseItems()) {
            RawMaterial rawMaterial = rawMaterialRepository.findById(itemDto.getRawMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée avec l'ID: " + itemDto.getRawMaterialId()));

            BigDecimal itemTotal = itemDto.getQuantity().multiply(itemDto.getUnitPrice());

            PurchaseItem purchaseItem = PurchaseItem.builder()
                    .purchase(existingPurchase)
                    .rawMaterial(rawMaterial)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .totalPrice(itemTotal)
                    .build();

            purchaseItemRepository.save(purchaseItem);

            // Update stock (add new quantity)
            try {
                stockService.updateRawMaterialStock(rawMaterial.getId(), itemDto.getQuantity());
            } catch (IllegalArgumentException e) {
                // If stock doesn't exist, create it
                RawMaterialStock newStock = RawMaterialStock.builder()
                        .rawMaterial(rawMaterial)
                        .quantity(itemDto.getQuantity())
                        .minimumQuantity(BigDecimal.valueOf(10))
                        .build();
                rawMaterialStockRepository.save(newStock);
            }

            newTotalAmount = newTotalAmount.add(itemTotal);
        }

        // STEP 5: Update purchase basic info
        existingPurchase.setSupplier(newSupplier);
        existingPurchase.setTotalAmount(newTotalAmount);
        Purchase updatedPurchase = purchaseRepository.save(existingPurchase);

        // STEP 6: Add new amount to new supplier's balance (could be same supplier)
        newSupplier.setBalance(newSupplier.getBalance() + newTotalAmount.doubleValue());
        supplierRepository.save(newSupplier);

        return purchaseMapper.toDto(updatedPurchase);
    }

    public void delete(Integer id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Achat non trouvé avec l'ID: " + id));

        // STEP 1: Restore stock from purchase items
        List<PurchaseItem> purchaseItems = purchaseItemRepository.findByPurchaseId(id);
        for (PurchaseItem item : purchaseItems) {
            // Restore stock (subtract the purchased quantity)
            Optional<RawMaterialStock> stockOpt = rawMaterialStockRepository.findByRawMaterialId(item.getRawMaterial().getId());
            if (stockOpt.isPresent()) {
                RawMaterialStock stock = stockOpt.get();
                stock.setQuantity(stock.getQuantity().subtract(item.getQuantity()));
                rawMaterialStockRepository.save(stock);
            }
        }

        // STEP 2: Update supplier balance (remove the purchase amount)
        Supplier supplier = purchase.getSupplier();
        supplier.setBalance(supplier.getBalance() - purchase.getTotalAmount().doubleValue());
        supplierRepository.save(supplier);

        // STEP 3: Delete the purchase (cascade will delete purchase items)
        purchaseRepository.deleteById(id);
    }

    public PageResponse<PurchaseDto> findByKeyword(String keyword, int page, int size) {
        System.out.println("Searching purchases with keyword: " + keyword);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Purchase> purchases = purchaseRepository.findByKeyword(keyword, pageable);
        System.out.println("Found " + purchases.getTotalElements() + " purchases");
        List<PurchaseDto> purchaseDtos = purchases.stream()
                .map(purchaseMapper::toDto)
                .toList();

        return PageResponse.<PurchaseDto>builder()
                .content(purchaseDtos)
                .number(purchases.getNumber())
                .size(purchases.getSize())
                .totalElements(purchases.getTotalElements())
                .totalPages(purchases.getTotalPages())
                .first(purchases.isFirst())
                .last(purchases.isLast())
                .build();
    }
}
