import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PaymentService } from '../../../../core/services/payment.service';
import { CustomerPayment } from '../../../../core/models/payment.model';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';

@Component({
  selector: 'app-customer-payments-history',
  standalone: true,
  imports: [CommonModule, PaginationComponent, SearchFilterComponent],
  templateUrl: './customer-payments-history.component.html',
  styleUrls: ['./customer-payments-history.component.css']
})
export class CustomerPaymentsHistoryComponent implements OnInit {
  payments: CustomerPayment[] = [];
  loading = false;

  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;

  // Search
  searchKeyword = '';

  constructor(private paymentService: PaymentService) {}

  ngOnInit(): void {
    this.loadPayments();
  }

  loadPayments(): void {
    this.loading = true;
    const search = this.searchKeyword.trim() || undefined;
    this.paymentService.getCustomerPayments(this.currentPage, this.pageSize, undefined, search)
      .subscribe({
        next: (response) => {
          this.payments = response.content;
          this.totalElements = response.totalElements;
          this.totalPages = response.totalPages;
          this.loading = false;
        },
        error: (error) => {
          console.error('Error loading payments:', error);
          this.loading = false;
        }
      });
  }

  onSearchChange(keyword: string): void {
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.loadPayments();
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.loadPayments();
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.currentPage = 0;
    this.loadPayments();
  }
}

