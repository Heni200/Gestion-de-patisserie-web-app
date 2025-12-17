export interface ProductStock {
  id?: number;
  product?: Product;
  quantity: number;
  minimumQuantity: number;
  createdDate?: string;
  lastModifiedDate?: string;
}

export interface UpdateProductStockRequest {
  quantity: number;
  minimumQuantity: number;
}

// Import Product interface
import { Product } from './product.model';
