import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Sale } from '../models/sale.model';
import { CreateSaleRequest } from '../models/create-sale-request.model';
import { PageResponse } from '../models/page-response.model';

@Injectable({
  providedIn: 'root'
})
export class SaleService {
  private baseUrl = `${environment.apiUrl}/sales`;

  constructor(private http: HttpClient) {}

  findAll(page: number = 0, size: number = 10, keyword?: string): Observable<PageResponse<Sale>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }

    return this.http.get<PageResponse<Sale>>(`${this.baseUrl}`, { params });
  }

  findById(id: number): Observable<Sale> {
    return this.http.get<Sale>(`${this.baseUrl}/${id}`);
  }

  create(sale: CreateSaleRequest): Observable<Sale> {
    return this.http.post<Sale>(`${this.baseUrl}`, sale);
  }

  update(id: number, sale: CreateSaleRequest): Observable<Sale> {
    return this.http.put<Sale>(`${this.baseUrl}/${id}`, sale);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
