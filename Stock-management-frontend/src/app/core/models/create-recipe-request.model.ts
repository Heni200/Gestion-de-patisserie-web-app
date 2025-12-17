export interface CreateRecipeRequest {
  productId: number;
  rawMaterialId: number;
  quantityPerKg: number;
  unit: string;
}
