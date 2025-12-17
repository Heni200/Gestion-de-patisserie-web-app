package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.CreateRecipeRequest;
import com.DK_Soft.Stock_management.dto.RecipeDto;
import com.DK_Soft.Stock_management.service.RecipeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("recipes")
@RequiredArgsConstructor
@Tag(name = "Recipes")
@PreAuthorize("hasRole('ADMIN')")
public class RecipeController {
    
    private final RecipeService recipeService;
    
    @PostMapping
    public ResponseEntity<RecipeDto> createRecipe(@RequestBody @Valid CreateRecipeRequest request) {
        RecipeDto recipe = recipeService.createRecipe(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(recipe);
    }
    
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<RecipeDto>> getRecipesByProduct(@PathVariable Integer productId) {
        List<RecipeDto> recipes = recipeService.getRecipesByProductId(productId);
        return ResponseEntity.ok(recipes);
    }
    
    @GetMapping
    public ResponseEntity<List<RecipeDto>> getAllRecipes() {
        List<RecipeDto> recipes = recipeService.getAllRecipes();
        return ResponseEntity.ok(recipes);
    }
    
    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Integer recipeId) {
        recipeService.deleteRecipe(recipeId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/product/{productId}")
    public ResponseEntity<Void> deleteRecipesByProduct(@PathVariable Integer productId) {
        recipeService.deleteRecipesByProductId(productId);
        return ResponseEntity.noContent().build();
    }
}
