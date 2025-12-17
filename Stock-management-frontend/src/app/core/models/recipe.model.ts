export interface Recipe {
  id?: number;
  productId: number;
  productName: string;
  rawMaterialId: number;
  rawMaterialName: string;
  quantityPerKg: number;
  unit: string;
}
