import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormArray, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ProductService } from '@app/core/services/product.service';
import { Category } from '@app/core/models/category.model';
import { CategoryService } from '@app/core/services/category.service';
import { Product } from '@app/core/models/product.model';
import { Recipe } from '@app/core/models/recipe.model';
import { RecipeService } from '@app/core/services/recipe.service';
import { RawMaterial } from '@app/core/models/raw-material.model';
import { RawMaterialService } from '@app/core/services/raw-material.service';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.css'],
})
export class ProductFormComponent implements OnInit {
  form!: FormGroup;
  id?: number;
  categories: Category[] = [];
  rawMaterials: RawMaterial[] = [];
  recipes: Recipe[] = [];
  isEditMode = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productService: ProductService,
    private readonly categoryService: CategoryService,
    private readonly recipeService: RecipeService,
    private readonly rawMaterialService: RawMaterialService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      price: [null, [Validators.required, Validators.min(0.01)]],
      categoryId: [null, Validators.required],
      recipes: this.fb.array([])
    });

    // Load categories for the select
    this.categoryService.findAllNoPagination().subscribe((cats: Category[]) => {
      this.categories = cats;
    });

    // Load raw materials for recipe selection
    this.rawMaterialService.findAllNoPagination().subscribe((materials: RawMaterial[]) => {
      this.rawMaterials = materials;
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.isEditMode = true;
      this.productService.findById(this.id).subscribe((p: Product) => {
        this.form.patchValue({
          name: p.name,
          description: p.description,
          price: p.price,
          categoryId: p.categoryId,
        });
        
        // Load existing recipes
        this.loadRecipes();
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const payload: Product = this.form.value;

    const obs = this.id
      ? this.productService.update(this.id, payload)
      : this.productService.create(payload);

    obs.subscribe((product: Product) => {
      if (this.id) {
        // Update recipes for existing product
        this.updateRecipes();
      } else {
        // Create recipes for new product
        this.createRecipes(product.id!);
      }
    });
  }

  get recipesArray(): FormArray {
    return this.form.get('recipes') as FormArray;
  }

  addRecipe(): void {
    const recipeForm = this.fb.group({
      rawMaterialId: [null, Validators.required],
      quantityPerKg: [null, [Validators.required, Validators.min(0.001)]],
      unit: ['kg', Validators.required]
    });
    this.recipesArray.push(recipeForm);
  }

  removeRecipe(index: number): void {
    this.recipesArray.removeAt(index);
  }

  private loadRecipes(): void {
    if (this.id) {
      this.recipeService.getRecipesByProduct(this.id).subscribe((recipes: Recipe[]) => {
        this.recipes = recipes;
        this.recipesArray.clear();
        recipes.forEach(recipe => {
          const recipeForm = this.fb.group({
            rawMaterialId: [recipe.rawMaterialId, Validators.required],
            quantityPerKg: [recipe.quantityPerKg, [Validators.required, Validators.min(0.001)]],
            unit: [recipe.unit, Validators.required]
          });
          this.recipesArray.push(recipeForm);
        });
      });
    }
  }

  private createRecipes(productId: number): void {
    const recipes = this.recipesArray.value;
    if (recipes.length > 0) {
      // Delete existing recipes first
      this.recipeService.deleteRecipesByProduct(productId).subscribe(() => {
        // Create new recipes
        recipes.forEach((recipe: any) => {
          this.recipeService.createRecipe({
            productId: productId,
            rawMaterialId: recipe.rawMaterialId,
            quantityPerKg: recipe.quantityPerKg,
            unit: recipe.unit
          }).subscribe();
        });
        this.router.navigate(['/products/list']);
      });
    } else {
      this.router.navigate(['/products/list']);
    }
  }

  private updateRecipes(): void {
    if (this.id) {
      this.recipeService.deleteRecipesByProduct(this.id).subscribe(() => {
        this.createRecipes(this.id!);
      });
    }
  }
}


