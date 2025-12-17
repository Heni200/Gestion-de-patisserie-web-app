import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { PaymentService } from '../../../../core/services/payment.service';
import { Customer } from '../../../../core/models/customer.model';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';

@Component({
  selector: 'app-customer-balances',
  standalone: true,
  imports: [CommonModule, PaginationComponent, SearchFilterComponent],
  templateUrl: './customer-balances.component.html',
  styleUrls: ['./customer-balances.component.css']
})
export class CustomerBalancesComponent implements OnInit {
  customers: Customer[] = [];
  loading = false;
  totalBalance = 0;

  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;

  // Search
  searchKeyword = '';

  constructor(
    private paymentService: PaymentService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCustomers();
    this.loadTotalBalance();
  }

  loadCustomers(): void {
    this.loading = true;
    this.paymentService.getCustomerBalances(this.currentPage, this.pageSize, this.searchKeyword || undefined)
      .subscribe({
        next: (response) => {
          this.customers = response.content;
          this.totalElements = response.totalElements;
          this.totalPages = response.totalPages;
          this.loading = false;
        },
        error: (error) => {
          console.error('Error loading customers:', error);
          this.loading = false;
        }
      });
  }

  loadTotalBalance(): void {
    this.paymentService.getTotalCustomerBalance().subscribe({
      next: (total) => {
        this.totalBalance = total;
      },
      error: (error) => {
        console.error('Error loading total balance:', error);
      }
    });
  }

  onSearchChange(keyword: string): void {
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.loadCustomers();
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.loadCustomers();
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.currentPage = 0;
    this.loadCustomers();
  }

  addPayment(customerId: number): void {
    this.router.navigate(['/payments/customer-payment-form'], {
      queryParams: { customerId }
    });
  }

  getBalanceClass(balance: number): string {
    if (balance === 0) return 'text-green-600 font-semibold';
    if (balance > 0) return 'text-red-600 font-semibold';
    return 'text-gray-600';
  }

  getBalanceStatus(balance: number): string {
    if (balance === 0) return 'Paid';
    if (balance > 0) return 'Unpaid';
    return 'Overpaid';
  }
}

