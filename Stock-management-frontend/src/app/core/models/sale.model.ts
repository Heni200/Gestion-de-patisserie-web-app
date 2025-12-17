export interface Sale {
  id?: number;
  saleNumber: string;
  customer?: Customer;
  totalAmount: number;
  paid: boolean;
  saleItems?: SaleItem[];
  createdDate?: string;
  lastModifiedDate?: string;
}

export interface SaleItem {
  id?: number;
  product?: Product;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  createdDate?: string;
  lastModifiedDate?: string;
}

export interface CreateSaleRequest {
  customerId: number;
  totalAmount: number;
  saleItems: CreateSaleItemRequest[];
}

export interface CreateSaleItemRequest {
  productId: number;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

// Import interfaces from other models
import { Customer } from './customer.model';
import { Product } from './product.model';
