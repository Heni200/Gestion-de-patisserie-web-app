package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.constants.StockConstants;
import com.DK_Soft.Stock_management.dto.CreateProductionEntryDto;
import com.DK_Soft.Stock_management.dto.ProductionEntryDto;
import com.DK_Soft.Stock_management.entity.*;
import com.DK_Soft.Stock_management.exception.BusinessException;
import com.DK_Soft.Stock_management.exception.InsufficientStockException;
import com.DK_Soft.Stock_management.exception.ResourceNotFoundException;
import com.DK_Soft.Stock_management.repository.*;
import com.DK_Soft.Stock_management.repository.ProductionRawMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductionService {
    
    private final ProductionEntryRepository productionEntryRepository;
    private final ProductRepository productRepository;
    private final ProductStockRepository productStockRepository;
    private final RecipeRepository recipeRepository;
    private final RawMaterialStockRepository rawMaterialStockRepository;
    private final ProductionRawMaterialRepository productionRawMaterialRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final StockValidationService stockValidationService;
    private final UserContextService userContextService;
    
    /**
     * Créer une nouvelle entrée de production et mettre à jour le stock
     */
    @Transactional
    public ProductionEntryDto createProductionEntry(CreateProductionEntryDto createDto) {
        log.info("Création d'une entrée de production pour le produit ID: {}, quantité: {}", 
                createDto.getProductId(), createDto.getQuantity());
        
        // Vérifier que le produit existe
        Product product = productRepository.findById(createDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", createDto.getProductId()));
        
        // Créer l'entrée de production
        ProductionEntry productionEntry = new ProductionEntry();
        productionEntry.setProduct(product);
        productionEntry.setQuantity(createDto.getQuantity());
        productionEntry.setNotes(createDto.getNotes());
        productionEntry.setProductionDate(createDto.getProductionDate() != null ?
                createDto.getProductionDate() : LocalDateTime.now());
        productionEntry.setCreatedBy(userContextService.getCurrentUsername());
        
        productionEntry = productionEntryRepository.save(productionEntry);
        
        // Mettre à jour le stock du produit
        updateProductStock(product, createDto.getQuantity());

        // Déduire les matières premières
        if (createDto.getRawMaterialsUsed() != null && !createDto.getRawMaterialsUsed().isEmpty()) {
            // Utiliser les matières premières spécifiées manuellement
            deductManualRawMaterials(productionEntry, createDto.getRawMaterialsUsed());
        } else {
            // Utiliser la recette automatique si disponible
            deductRawMaterialsFromStock(product, createDto.getQuantity());
        }

        log.info("Entrée de production créée avec succès. ID: {}", productionEntry.getId());

        return convertToDto(productionEntry);
    }
    
    /**
     * Mettre à jour le stock du produit après production
     */
    private void updateProductStock(Product product, Integer quantityProduced) {
        modifyProductStock(product, BigDecimal.valueOf(quantityProduced));
        log.info("Stock du produit {} mis à jour après production de {} unités",
                product.getName(), quantityProduced);
    }

    /**
     * Modifier le stock d'un produit (méthode réutilisable)
     */
    private void modifyProductStock(Product product, BigDecimal quantityChange) {
        ProductStock productStock = productStockRepository.findByProductId(product.getId());

        if (productStock == null) {
            productStock = createNewProductStock(product, quantityChange);
        } else {
            productStock.setQuantity(productStock.getQuantity().add(quantityChange));
        }

        productStock.setLastModifiedDate(LocalDateTime.now());
        productStockRepository.save(productStock);
    }

    /**
     * Créer un nouveau stock de produit
     */
    private ProductStock createNewProductStock(Product product, BigDecimal initialQuantity) {
        ProductStock productStock = new ProductStock();
        productStock.setProduct(product);
        productStock.setQuantity(initialQuantity);
        productStock.setMinimumQuantity(StockConstants.DEFAULT_MINIMUM_QUANTITY);
        return productStock;
    }
    
    /**
     * Déduire les matières premières du stock selon la recette du produit
     */
    private void deductRawMaterialsFromStock(Product product, Integer quantityProduced) {
        log.info("Déduction des matières premières pour la production de {} kg de {}",
                quantityProduced, product.getName());

        List<Recipe> recipes = getProductRecipes(product);
        if (recipes.isEmpty()) {
            logNoRecipeWarning(product);
            return;
        }

        recipes.forEach(recipe -> deductSingleRawMaterial(recipe, quantityProduced));

        log.info("Déduction des matières premières terminée pour la production de {} kg de {}",
                quantityProduced, product.getName());
    }

    private List<Recipe> getProductRecipes(Product product) {
        return recipeRepository.findByProductIdWithDetails(product.getId());
    }

    private void logNoRecipeWarning(Product product) {
        log.warn("Aucune recette trouvée pour le produit {}. Aucune matière première ne sera déduite.",
                product.getName());
    }

    private void deductSingleRawMaterial(Recipe recipe, Integer quantityProduced) {
        BigDecimal quantityNeeded = calculateQuantityNeeded(recipe, quantityProduced);

        log.info("Matière première {}: {} {} nécessaires pour {} kg de produit",
                recipe.getRawMaterial().getName(),
                quantityNeeded,
                recipe.getUnit(),
                quantityProduced);

        RawMaterialStock stock = getRawMaterialStock(recipe.getRawMaterial());
        validateSufficientStock(stock, quantityNeeded, recipe.getRawMaterial().getName());
        updateRawMaterialStock(stock, quantityNeeded);
    }

    private BigDecimal calculateQuantityNeeded(Recipe recipe, Integer quantityProduced) {
        return recipe.getQuantityPerKg().multiply(BigDecimal.valueOf(quantityProduced));
    }

    private RawMaterialStock getRawMaterialStock(RawMaterial rawMaterial) {
        return rawMaterialStockRepository
                .findByRawMaterialId(rawMaterial.getId())
                .orElseThrow(() -> {
                    log.error("Stock de la matière première {} non trouvé", rawMaterial.getName());
                    return new ResourceNotFoundException("RawMaterialStock", "rawMaterialId", rawMaterial.getId());
                });
    }

    private void validateSufficientStock(RawMaterialStock stock, BigDecimal quantityNeeded, String materialName) {
        stockValidationService.validateSufficientRawMaterialStock(stock, quantityNeeded, materialName);
    }

    private void updateRawMaterialStock(RawMaterialStock stock, BigDecimal quantityNeeded) {
        BigDecimal newQuantity = stock.getQuantity().subtract(quantityNeeded);
        stock.setQuantity(newQuantity);
        stock.setLastModifiedDate(LocalDateTime.now());
        rawMaterialStockRepository.save(stock);

        log.info("Matière première {} déduite. Nouvelle quantité: {}",
                stock.getRawMaterial().getName(), newQuantity);
    }

    /**
     * Déduire les matières premières spécifiées manuellement et les sauvegarder
     */
    private void deductManualRawMaterials(ProductionEntry productionEntry, List<CreateProductionEntryDto.RawMaterialUsedDto> rawMaterialsUsed) {
        log.info("Déduction manuelle de {} matières premières", rawMaterialsUsed.size());

        for (CreateProductionEntryDto.RawMaterialUsedDto materialUsed : rawMaterialsUsed) {
            try {
                // Récupérer le stock de la matière première
                RawMaterialStock rawMaterialStock = rawMaterialStockRepository
                        .findByRawMaterialId(materialUsed.getRawMaterialId())
                        .orElseThrow(() -> new ResourceNotFoundException("RawMaterialStock", "rawMaterialId", materialUsed.getRawMaterialId()));

                // Vérifier si le stock est suffisant (utilisation du service de validation)
                stockValidationService.validateSufficientStock(rawMaterialStock, materialUsed.getQuantityUsed());

                // Déduire la quantité du stock
                BigDecimal newQuantity = rawMaterialStock.getQuantity().subtract(materialUsed.getQuantityUsed());
                rawMaterialStock.setQuantity(newQuantity);
                rawMaterialStock.setLastModifiedDate(LocalDateTime.now());
                rawMaterialStockRepository.save(rawMaterialStock);

                // Sauvegarder la matière première utilisée
                RawMaterial rawMaterial = rawMaterialRepository.findById(materialUsed.getRawMaterialId())
                        .orElseThrow(() -> new ResourceNotFoundException("RawMaterial", "id", materialUsed.getRawMaterialId()));

                ProductionRawMaterial productionRawMaterial = new ProductionRawMaterial();
                productionRawMaterial.setProductionEntry(productionEntry);
                productionRawMaterial.setRawMaterial(rawMaterial);
                productionRawMaterial.setQuantityUsed(materialUsed.getQuantityUsed());
                productionRawMaterialRepository.save(productionRawMaterial);

                log.info("Matière première {} déduite et sauvegardée. Quantité utilisée: {}, Nouvelle quantité en stock: {}",
                        rawMaterialStock.getRawMaterial().getName(),
                        materialUsed.getQuantityUsed(),
                        newQuantity);

            } catch (ResourceNotFoundException | InsufficientStockException e) {
                // Re-throw business exceptions
                throw e;
            } catch (Exception e) {
                log.error("Erreur lors de la déduction de la matière première ID {}: {}",
                        materialUsed.getRawMaterialId(), e.getMessage());
                throw new BusinessException("Erreur lors de la déduction des matières premières: " + e.getMessage(), e);
            }
        }

        log.info("Déduction manuelle des matières premières terminée");
    }

    /**
     * Récupérer toutes les entrées de production avec pagination
     */
    public Page<ProductionEntryDto> getAllProductionEntries(Pageable pageable) {
        try {
            return productionEntryRepository.findAll(pageable)
                    .map(this::convertToDto);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des entrées de production", e);
            // Retourner une page vide en cas d'erreur
            return Page.empty(pageable);
        }
    }
    
    /**
     * Rechercher les entrées de production par mot-clé
     */
    public Page<ProductionEntryDto> findByKeyword(String keyword, Pageable pageable) {
        return productionEntryRepository.findByKeyword(keyword, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Récupérer les entrées de production par produit
     */
    public Page<ProductionEntryDto> getProductionEntriesByProduct(Integer productId, Pageable pageable) {
        return productionEntryRepository.findByProductIdOrderByProductionDateDesc(productId, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Récupérer les entrées de production par période
     */
    public Page<ProductionEntryDto> getProductionEntriesByPeriod(
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return productionEntryRepository.findByProductionDateBetween(startDate, endDate, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Récupérer les dernières entrées de production
     */
    public List<ProductionEntryDto> getRecentProductionEntries() {
        return productionEntryRepository.findTop10ByOrderByCreatedDateDesc()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Récupérer une entrée de production par ID
     */
    public ProductionEntryDto getProductionEntryById(Long id) {
        ProductionEntry productionEntry = productionEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionEntry", "id", id));
        return convertToDto(productionEntry);
    }
    
    /**
     * Mettre à jour une entrée de production
     */
    @Transactional
    public ProductionEntryDto updateProductionEntry(Long id, CreateProductionEntryDto updateDto) {
        log.info("Mise à jour de l'entrée de production ID: {}", id);

        ProductionEntry productionEntry = productionEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionEntry", "id", id));

        // Récupérer l'ancienne quantité pour ajuster le stock
        Integer oldQuantity = productionEntry.getQuantity();

        // Vérifier que le produit existe
        Product product = productRepository.findById(updateDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", updateDto.getProductId()));
        
        // Mettre à jour les champs
        productionEntry.setProduct(product);
        productionEntry.setQuantity(updateDto.getQuantity());
        productionEntry.setNotes(updateDto.getNotes());
        if (updateDto.getProductionDate() != null) {
            productionEntry.setProductionDate(updateDto.getProductionDate());
        }
        
        productionEntry = productionEntryRepository.save(productionEntry);
        
        // Ajuster le stock : soustraire l'ancienne quantité et ajouter la nouvelle
        adjustProductStock(product, oldQuantity, updateDto.getQuantity());
        
        log.info("Entrée de production mise à jour avec succès. ID: {}", id);
        
        return convertToDto(productionEntry);
    }
    
    /**
     * Ajuster le stock du produit lors d'une mise à jour
     */
    private void adjustProductStock(Product product, Integer oldQuantity, Integer newQuantity) {
        BigDecimal difference = BigDecimal.valueOf(newQuantity - oldQuantity);
        modifyProductStock(product, difference);

        log.info("Stock du produit {} ajusté. Différence: {}",
                product.getName(), difference);
    }
    
    /**
     * Supprimer une entrée de production (et ajuster le stock)
     */
    @Transactional
    public void deleteProductionEntry(Long id) {
        ProductionEntry productionEntry = productionEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionEntry", "id", id));

        // Ajuster le stock en soustrayant la quantité produite
        ProductStock productStock = productStockRepository.findByProductId(productionEntry.getProduct().getId());
        if (productStock == null) {
            throw new ResourceNotFoundException("ProductStock", "productId", productionEntry.getProduct().getId());
        }

        BigDecimal quantityToSubtract = BigDecimal.valueOf(productionEntry.getQuantity());
        BigDecimal newQuantity = productStock.getQuantity().subtract(quantityToSubtract);

        // S'assurer que la quantité ne devient pas négative
        if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            newQuantity = BigDecimal.ZERO;
        }

        productStock.setQuantity(newQuantity);
        productStock.setLastModifiedDate(LocalDateTime.now());
        productStockRepository.save(productStock);

        productionEntryRepository.delete(productionEntry);

        log.info("Entrée de production supprimée. ID: {}, Stock ajusté pour le produit: {}",
                id, productionEntry.getProduct().getName());
    }
    
    /**
     * Convertir une entité en DTO
     */
    private ProductionEntryDto convertToDto(ProductionEntry productionEntry) {
        ProductionEntryDto dto = new ProductionEntryDto();
        dto.setId(productionEntry.getId());

        // Gérer le cas où le produit pourrait être null ou non chargé
        if (productionEntry.getProduct() != null) {
            try {
                dto.setProductId(productionEntry.getProduct().getId());
                dto.setProductName(productionEntry.getProduct().getName());
            } catch (Exception e) {
                log.warn("Erreur lors du chargement du produit pour l'entrée de production {}: {}",
                        productionEntry.getId(), e.getMessage());
                dto.setProductId(null);
                dto.setProductName("Produit non trouvé");
            }
        } else {
            dto.setProductId(null);
            dto.setProductName("Produit non trouvé");
        }

        dto.setQuantity(productionEntry.getQuantity());
        dto.setNotes(productionEntry.getNotes());
        dto.setProductionDate(productionEntry.getProductionDate());
        dto.setCreatedDate(productionEntry.getCreatedDate());
        dto.setCreatedBy(productionEntry.getCreatedBy());

        // Charger les matières premières utilisées
        List<ProductionRawMaterial> rawMaterials = productionRawMaterialRepository.findByProductionEntryId(productionEntry.getId().intValue());
        List<ProductionEntryDto.RawMaterialUsedDto> rawMaterialDtos = rawMaterials.stream()
                .map(prm -> new ProductionEntryDto.RawMaterialUsedDto(
                        prm.getRawMaterial().getId(),
                        prm.getRawMaterial().getName(),
                        prm.getQuantityUsed(),
                        prm.getRawMaterial().getUnit()
                ))
                .collect(Collectors.toList());
        dto.setRawMaterialsUsed(rawMaterialDtos);

        return dto;
    }
}
