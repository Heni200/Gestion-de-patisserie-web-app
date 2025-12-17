package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.CreateProductionEntryDto;
import com.DK_Soft.Stock_management.dto.ProductionEntryDto;
import com.DK_Soft.Stock_management.service.ProductionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("production")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class ProductionController {
    
    private final ProductionService productionService;
    
    /**
     * Créer une nouvelle entrée de production
     */
    @PostMapping
    public ResponseEntity<ProductionEntryDto> createProductionEntry(
            @Valid @RequestBody CreateProductionEntryDto createDto) {
        log.info("Requête de création d'entrée de production: {}", createDto);
        
        try {
            ProductionEntryDto createdEntry = productionService.createProductionEntry(createDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEntry);
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'entrée de production", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Récupérer toutes les entrées de production avec pagination
     */
    @GetMapping
    public ResponseEntity<Page<ProductionEntryDto>> getAllProductionEntries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "productionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(name = "keyword", required = false) String keyword) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ProductionEntryDto> productionEntries;
        if (keyword != null && !keyword.trim().isEmpty()) {
            productionEntries = productionService.findByKeyword(keyword, pageable);
        } else {
            productionEntries = productionService.getAllProductionEntries(pageable);
        }
        return ResponseEntity.ok(productionEntries);
    }
    
    /**
     * Récupérer les entrées de production par produit
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ProductionEntryDto>> getProductionEntriesByProduct(
            @PathVariable Integer productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductionEntryDto> productionEntries = 
                productionService.getProductionEntriesByProduct(productId, pageable);
        return ResponseEntity.ok(productionEntries);
    }
    
    /**
     * Récupérer les entrées de production par période
     */
    @GetMapping("/period")
    public ResponseEntity<Page<ProductionEntryDto>> getProductionEntriesByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("productionDate").descending());
        Page<ProductionEntryDto> productionEntries = 
                productionService.getProductionEntriesByPeriod(startDate, endDate, pageable);
        return ResponseEntity.ok(productionEntries);
    }
    
    /**
     * Récupérer les dernières entrées de production
     */
    @GetMapping("/recent")
    public ResponseEntity<List<ProductionEntryDto>> getRecentProductionEntries() {
        List<ProductionEntryDto> recentEntries = productionService.getRecentProductionEntries();
        return ResponseEntity.ok(recentEntries);
    }
    
    /**
     * Test simple pour vérifier la connectivité
     */
    @GetMapping("/test")
    @PreAuthorize("permitAll()")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Production service is working!");
    }
    
    /**
     * Récupérer une entrée de production par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductionEntryDto> getProductionEntryById(@PathVariable Long id) {
        try {
            ProductionEntryDto productionEntry = productionService.getProductionEntryById(id);
            return ResponseEntity.ok(productionEntry);
        } catch (RuntimeException e) {
            log.error("Entrée de production non trouvée: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Mettre à jour une entrée de production
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductionEntryDto> updateProductionEntry(
            @PathVariable Long id,
            @Valid @RequestBody CreateProductionEntryDto updateDto) {
        log.info("Requête de mise à jour d'entrée de production ID: {}, données: {}", id, updateDto);
        
        try {
            ProductionEntryDto updatedEntry = productionService.updateProductionEntry(id, updateDto);
            return ResponseEntity.ok(updatedEntry);
        } catch (RuntimeException e) {
            log.error("Erreur lors de la mise à jour de l'entrée de production: {}", id, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Erreur inattendue lors de la mise à jour de l'entrée de production: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Supprimer une entrée de production
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductionEntry(@PathVariable Long id) {
        try {
            productionService.deleteProductionEntry(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Erreur lors de la suppression de l'entrée de production: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }
}
