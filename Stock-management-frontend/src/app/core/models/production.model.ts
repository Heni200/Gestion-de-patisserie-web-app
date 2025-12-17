export interface RawMaterialUsed {
  rawMaterialId: number;
  quantityUsed: number;
}

export interface RawMaterialUsedInfo {
  rawMaterialId: number;
  rawMaterialName: string;
  quantityUsed: number;
  unit: string;
}

export interface ProductionEntry {
  id?: number;
  productId: number;
  productName?: string;
  quantity: number;
  productionDate?: string;
  rawMaterialsUsed?: RawMaterialUsedInfo[];
}

export interface CreateProductionEntry {
  productId: number;
  quantity: number;
  productionDate?: string;
  rawMaterialsUsed?: RawMaterialUsed[];
}

export interface PageResponse<T> {
  content: T[];
  pageNumber?: number;
  number?: number;
  pageSize?: number;
  size?: number;
  totalElements: number;
  totalPages: number;
}


