export interface Product {
  id?: number;
  name: string;
  description?: string;
  price: number;
  categoryId: number;
  categoryName?: string;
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


