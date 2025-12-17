import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { PageResponse, RawMaterial } from '@app/core/models/raw-material.model';

@Injectable({ providedIn: 'root' })
export class RawMaterialService {
  private readonly baseUrl = `${environment.apiUrl}/raw-materials`;

  constructor(private readonly http: HttpClient) {}

  create(payload: RawMaterial): Observable<RawMaterial> {
    return this.http.post<RawMaterial>(this.baseUrl, payload);
  }

  update(id: number, payload: RawMaterial): Observable<RawMaterial> {
    return this.http.put<RawMaterial>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  findById(id: number): Observable<RawMaterial> {
    return this.http.get<RawMaterial>(`${this.baseUrl}/${id}`);
  }

  findAll(page = 0, size = 10, keyword?: string): Observable<PageResponse<RawMaterial>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    return this.http.get<PageResponse<RawMaterial>>(this.baseUrl, { params });
  }

  findAllNoPagination(): Observable<RawMaterial[]> {
    return this.http.get<RawMaterial[]>(`${this.baseUrl}/all`);
  }
}


