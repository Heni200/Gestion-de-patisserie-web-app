export interface RawMaterialStock {
  id?: number;
  rawMaterialId: number;
  rawMaterialName?: string;
  quantity: number;
  minimumQuantity: number;
  unit?: string;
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


