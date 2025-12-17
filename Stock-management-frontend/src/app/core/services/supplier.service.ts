import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { PageResponse, Supplier } from '@app/core/models/supplier.model';

@Injectable({ providedIn: 'root' })
export class SupplierService {
  private readonly baseUrl = `${environment.apiUrl}/suppliers`;

  constructor(private readonly http: HttpClient) {}

  create(payload: Supplier): Observable<Supplier> {
    return this.http.post<Supplier>(this.baseUrl, payload);
  }

  update(id: number, payload: Supplier): Observable<Supplier> {
    return this.http.put<Supplier>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  findById(id: number): Observable<Supplier> {
    return this.http.get<Supplier>(`${this.baseUrl}/${id}`);
  }

  findAll(page = 0, size = 10, keyword?: string): Observable<PageResponse<Supplier>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    return this.http.get<PageResponse<Supplier>>(this.baseUrl, { params });
  }

  findAllNoPagination(): Observable<Supplier[]> {
    return this.http.get<Supplier[]>(`${this.baseUrl}/all`);
  }
}


