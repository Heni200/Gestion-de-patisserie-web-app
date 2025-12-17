import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { SaleService } from '../../../../core/services/sale.service';
import { NotificationService } from '../../../../shared/services/notification.service';
import { Sale } from '../../../../core/models/sale.model';
import { PageResponse } from '../../../../core/models/page-response.model';
import { SearchFilterComponent } from '../../../../shared/components/search-filter/search-filter.component';
import { PaginationComponent } from '../../../../shared/components/pagination/pagination.component';

@Component({
  selector: 'app-sales-list',
  standalone: true,
  imports: [CommonModule, RouterModule, SearchFilterComponent, PaginationComponent],
  templateUrl: './sales-list.component.html',
  styleUrls: ['./sales-list.component.css']
})
export class SalesListComponent implements OnInit {
  sales: Sale[] = [];
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';

  constructor(
    private saleService: SaleService,
    private router: Router,
    private notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.saleService.findAll(this.currentPage, this.pageSize, this.searchKeyword).subscribe({
      next: (response: PageResponse<Sale>) => {
        this.sales = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
      },
      error: (error: any) => {
        console.error('Error fetching sales:', error);
        this.notificationService.error('Error loading sales');
      }
    });
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.fetch();
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.currentPage = 0;
    this.fetch();
  }

  onSearchChange(keyword: string): void {
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.fetch();
  }

  onNewSale(): void {
    this.router.navigate(['/sales/new']);
  }

  onEdit(sale: Sale): void {
    this.router.navigate(['/sales', sale.id, 'edit']);
  }

  onViewDetail(sale: Sale): void {
    if (!sale.id) {
      console.error('Sale ID is missing:', sale);
      this.notificationService.error('Cannot view sale details: ID is missing');
      return;
    }
    this.router.navigate(['/sales', sale.id]);
  }
}
