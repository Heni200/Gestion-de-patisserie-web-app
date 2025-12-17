import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { CreateProductionEntry, PageResponse, ProductionEntry } from '@app/core/models/production.model';

@Injectable({ providedIn: 'root' })
export class ProductionService {
  private readonly baseUrl = `${environment.apiUrl}/production`;

  constructor(private readonly http: HttpClient) {}

  create(payload: CreateProductionEntry): Observable<ProductionEntry> {
    return this.http.post<ProductionEntry>(this.baseUrl, payload);
  }

  findAll(page = 0, size = 10, sortBy = 'productionDate', sortDir: 'asc' | 'desc' = 'desc', keyword?: string): Observable<PageResponse<ProductionEntry>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sortBy', sortBy).set('sortDir', sortDir);
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    
    const url = this.baseUrl;
    console.log('FindAll URL:', url);
    console.log('FindAll params:', params.toString());
    
    return this.http.get<PageResponse<ProductionEntry>>(url, { params });
  }

  findRecent(): Observable<ProductionEntry[]> {
    return this.http.get<ProductionEntry[]>(`${this.baseUrl}/recent`);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  update(id: number, payload: CreateProductionEntry): Observable<ProductionEntry> {
    const url = `${this.baseUrl}/${id}`;
    console.log('Update URL:', url);
    console.log('Update payload:', payload);
    return this.http.put<ProductionEntry>(url, payload);
  }

  findById(id: number): Observable<ProductionEntry> {
    return this.http.get<ProductionEntry>(`${this.baseUrl}/${id}`);
  }
}


