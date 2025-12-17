import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { PaymentService } from '../../../../core/services/payment.service';
import { Supplier } from '../../../../core/models/supplier.model';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';

@Component({
  selector: 'app-supplier-balances',
  standalone: true,
  imports: [CommonModule, PaginationComponent, SearchFilterComponent],
  templateUrl: './supplier-balances.component.html',
  styleUrls: ['./supplier-balances.component.css']
})
export class SupplierBalancesComponent implements OnInit {
  suppliers: Supplier[] = [];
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
    this.loadSuppliers();
    this.loadTotalBalance();
  }

  loadSuppliers(): void {
    this.loading = true;
    this.paymentService.getSupplierBalances(this.currentPage, this.pageSize, this.searchKeyword || undefined)
      .subscribe({
        next: (response) => {
          this.suppliers = response.content;
          this.totalElements = response.totalElements;
          this.totalPages = response.totalPages;
          this.loading = false;
        },
        error: (error) => {
          console.error('Error loading suppliers:', error);
          this.loading = false;
        }
      });
  }

  loadTotalBalance(): void {
    this.paymentService.getTotalSupplierBalance().subscribe({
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
    this.loadSuppliers();
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.loadSuppliers();
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.currentPage = 0;
    this.loadSuppliers();
  }

  addPayment(supplierId: number): void {
    this.router.navigate(['/payments/supplier-payment-form'], {
      queryParams: { supplierId }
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

