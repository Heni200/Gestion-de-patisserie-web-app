import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { PageResponse, RawMaterialStock } from '@app/core/models/raw-material-stock.model';

@Injectable({ providedIn: 'root' })
export class RawMaterialStockService {
  private readonly baseUrl = `${environment.apiUrl}/stocks/raw-materials`;

  constructor(private readonly http: HttpClient) {}

  findAll(page = 0, size = 10, keyword?: string): Observable<PageResponse<RawMaterialStock>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }
    return this.http.get<PageResponse<RawMaterialStock>>(this.baseUrl, { params });
  }

  findByRawMaterialId(rawMaterialId: number): Observable<RawMaterialStock> {
    return this.http.get<RawMaterialStock>(`${this.baseUrl}/by-material/${rawMaterialId}`);
  }
}


