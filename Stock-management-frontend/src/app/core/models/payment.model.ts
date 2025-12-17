// Simplified payment models matching backend DTOs
export interface CustomerPayment {
  id?: number;
  customerId: number;
  customerName?: string;
  amount: number;
  paymentDate: string;
  notes?: string;
}

export interface SupplierPayment {
  id?: number;
  supplierId: number;
  supplierName?: string;
  amount: number;
  paymentDate: string;
  notes?: string;
}

// Page response for pagination
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

