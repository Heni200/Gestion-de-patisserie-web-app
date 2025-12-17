export interface PurchaseItem {
  id?: number;
  rawMaterialId: number;
  rawMaterialName?: string;
  quantity: number;
  unitPrice: number;
  totalPrice?: number;
}

export interface Purchase {
  id?: number;
  purchaseNumber?: string;
  supplierId: number;
  supplierName?: string;
  totalAmount?: number;
  paid?: boolean;
  purchaseItems: PurchaseItem[];
  createdDate?: string;
  lastModifiedDate?: string;
}

export interface PageResponse<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first?: boolean;
  last?: boolean;
}


