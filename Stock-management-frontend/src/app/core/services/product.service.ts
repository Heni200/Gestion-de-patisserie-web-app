import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { PageResponse, Product } from '@app/core/models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly baseUrl = `${environment.apiUrl}/products`;

  constructor(private readonly http: HttpClient) {}

  create(product: Product): Observable<Product> {
    return this.http.post<Product>(this.baseUrl, product);
  }

  update(id: number, product: Product): Observable<Product> {
    return this.http.put<Product>(`${this.baseUrl}/${id}`, product);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  findById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.baseUrl}/${id}`);
  }

  findAll(page = 0, size = 10, keyword?: string, categoryId?: number): Observable<PageResponse<Product>> {
    let params = new HttpParams().set('page', page).set('size', size);
    
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    
    if (categoryId) {
      params = params.set('categoryId', categoryId);
    }
    
    return this.http.get<PageResponse<Product>>(this.baseUrl, { params });
  }

  findAllNoPagination(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.baseUrl}/all`);
  }

  findByCategory(categoryId: number): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.baseUrl}/by-category/${categoryId}`);
  }
}


