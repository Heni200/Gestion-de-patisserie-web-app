import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { PageResponse, Purchase } from '@app/core/models/purchase.model';

@Injectable({ providedIn: 'root' })
export class PurchaseService {
  private readonly baseUrl = `${environment.apiUrl}/purchases`;

  constructor(private readonly http: HttpClient) {}

  create(payload: Purchase): Observable<Purchase> {
    return this.http.post<Purchase>(this.baseUrl, payload);
  }

  update(id: number, payload: Purchase): Observable<Purchase> {
    return this.http.put<Purchase>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  findById(id: number): Observable<Purchase> {
    return this.http.get<Purchase>(`${this.baseUrl}/${id}`);
  }

  findAll(page = 0, size = 10, keyword?: string): Observable<PageResponse<Purchase>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    return this.http.get<PageResponse<Purchase>>(this.baseUrl, { params });
  }
}


