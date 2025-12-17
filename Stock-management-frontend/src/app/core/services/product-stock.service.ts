import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProductStock } from '../models/product-stock.model';
import { UpdateProductStockRequest } from '../models/product-stock.model';
import { PageResponse } from '../models/page-response.model';

@Injectable({
  providedIn: 'root'
})
export class ProductStockService {
  private baseUrl = `${environment.apiUrl}/product-stocks`;

  constructor(private http: HttpClient) {}

  findAll(page: number = 0, size: number = 10, keyword?: string): Observable<PageResponse<ProductStock>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }

    return this.http.get<PageResponse<ProductStock>>(`${this.baseUrl}`, { params });
  }

  findById(id: number): Observable<ProductStock> {
    return this.http.get<ProductStock>(`${this.baseUrl}/${id}`);
  }

  create(productId: number, request: UpdateProductStockRequest): Observable<ProductStock> {
    return this.http.post<ProductStock>(`${this.baseUrl}`, { productId, ...request });
  }

  update(id: number, request: UpdateProductStockRequest): Observable<ProductStock> {
    return this.http.put<ProductStock>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
