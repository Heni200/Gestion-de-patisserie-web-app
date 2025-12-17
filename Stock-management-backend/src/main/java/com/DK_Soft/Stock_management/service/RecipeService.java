package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.CreateRecipeRequest;
import com.DK_Soft.Stock_management.dto.RecipeDto;
import com.DK_Soft.Stock_management.entity.Product;
import com.DK_Soft.Stock_management.entity.RawMaterial;
import com.DK_Soft.Stock_management.entity.Recipe;
import com.DK_Soft.Stock_management.mapper.RecipeMapper;
import com.DK_Soft.Stock_management.repository.ProductRepository;
import com.DK_Soft.Stock_management.repository.RawMaterialRepository;
import com.DK_Soft.Stock_management.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RecipeService {
    
    private final RecipeRepository recipeRepository;
    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RecipeMapper recipeMapper;
    
    public RecipeDto createRecipe(CreateRecipeRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        RawMaterial rawMaterial = rawMaterialRepository.findById(request.getRawMaterialId())
                .orElseThrow(() -> new RuntimeException("Raw Material not found"));
        
        Recipe recipe = Recipe.builder()
                .product(product)
                .rawMaterial(rawMaterial)
                .quantityPerKg(request.getQuantityPerKg())
                .unit(request.getUnit())
                .build();
        
        Recipe savedRecipe = recipeRepository.save(recipe);
        return recipeMapper.toDto(savedRecipe);
    }
    
    public List<RecipeDto> getRecipesByProductId(Integer productId) {
        List<Recipe> recipes = recipeRepository.findByProductIdWithDetails(productId);
        return recipes.stream()
                .map(recipeMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public void deleteRecipe(Integer recipeId) {
        recipeRepository.deleteById(recipeId);
    }
    
    public void deleteRecipesByProductId(Integer productId) {
        recipeRepository.deleteByProductId(productId);
    }
    
    public List<RecipeDto> getAllRecipes() {
        return recipeRepository.findAll().stream()
                .map(recipeMapper::toDto)
                .collect(Collectors.toList());
    }
}
