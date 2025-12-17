export interface RawMaterial {
  id?: number;
  name: string;
  description?: string;
  unitPrice: number;
  unit?: string;
  createdDate?: string;
  lastModifiedDate?: string;
}

export interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
}


