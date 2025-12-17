import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CustomerPayment, SupplierPayment, PageResponse } from '../models/payment.model';
import { Customer } from '../models/customer.model';
import { Supplier } from '../models/supplier.model';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private baseUrl = `${environment.apiUrl}/payments`;

  constructor(private http: HttpClient) {}

  // Customer Balances
  getCustomerBalances(page: number = 0, size: number = 10, search?: string): Observable<PageResponse<Customer>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<PageResponse<Customer>>(`${this.baseUrl}/customers/balances`, { params });
  }

  getTotalCustomerBalance(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/customers/balances/total`);
  }

  // Supplier Balances
  getSupplierBalances(page: number = 0, size: number = 10, search?: string): Observable<PageResponse<Supplier>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<PageResponse<Supplier>>(`${this.baseUrl}/suppliers/balances`, { params });
  }

  getTotalSupplierBalance(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/suppliers/balances/total`);
  }

  // Customer Payments
  createCustomerPayment(payment: CustomerPayment): Observable<CustomerPayment> {
    return this.http.post<CustomerPayment>(`${this.baseUrl}/customers`, payment);
  }

  getCustomerPayments(page: number = 0, size: number = 10, customerId?: number, search?: string): Observable<PageResponse<CustomerPayment>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (customerId) {
      params = params.set('customerId', customerId.toString());
    }

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<PageResponse<CustomerPayment>>(`${this.baseUrl}/customers`, { params });
  }

  // Supplier Payments
  createSupplierPayment(payment: SupplierPayment): Observable<SupplierPayment> {
    return this.http.post<SupplierPayment>(`${this.baseUrl}/suppliers`, payment);
  }

  getSupplierPayments(page: number = 0, size: number = 10, supplierId?: number, search?: string): Observable<PageResponse<SupplierPayment>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (supplierId) {
      params = params.set('supplierId', supplierId.toString());
    }

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<PageResponse<SupplierPayment>>(`${this.baseUrl}/suppliers`, { params });
  }
}

