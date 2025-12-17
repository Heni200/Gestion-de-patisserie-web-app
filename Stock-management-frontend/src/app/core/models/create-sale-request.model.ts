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
