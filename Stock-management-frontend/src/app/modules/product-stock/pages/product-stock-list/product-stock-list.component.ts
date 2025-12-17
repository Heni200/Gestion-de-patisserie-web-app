import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ProductStockService } from '../../../../core/services/product-stock.service';
import { NotificationService } from '../../../../shared/services/notification.service';
import { ProductStock } from '../../../../core/models/product-stock.model';
import { PageResponse } from '../../../../core/models/page-response.model';
import { SearchFilterComponent } from '../../../../shared/components/search-filter/search-filter.component';
import { PaginationComponent } from '../../../../shared/components/pagination/pagination.component';

@Component({
  selector: 'app-product-stock-list',
  standalone: true,
  imports: [CommonModule, RouterModule, SearchFilterComponent, PaginationComponent],
  templateUrl: './product-stock-list.component.html',
  styleUrls: ['./product-stock-list.component.css']
})
export class ProductStockListComponent implements OnInit {
  productStocks: ProductStock[] = [];
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';
  
  // Make Math available in template
  Math = Math;

  constructor(
    private productStockService: ProductStockService,
    private router: Router,
    private notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.productStockService.findAll(this.currentPage, this.pageSize, this.searchKeyword).subscribe({
      next: (response: PageResponse<ProductStock>) => {
        this.productStocks = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
      },
      error: (error: any) => {
        console.error('Error fetching product stocks:', error);
        this.notificationService.error('Error loading product stocks');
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

  onNewProductStock(): void {
    this.router.navigate(['/product-stock/new']);
  }

  onEdit(productStock: ProductStock): void {
    this.router.navigate(['/product-stock', productStock.id, 'edit']);
  }

  getStatusBadgeClass(quantity: number, minimumQuantity: number): string {
    if (quantity <= 0) {
      return 'bg-red-100 text-red-800';
    } else if (quantity <= minimumQuantity) {
      return 'bg-yellow-100 text-yellow-800';
    } else {
      return 'bg-green-100 text-green-800';
    }
  }

  getStatusText(quantity: number, minimumQuantity: number): string {
    if (quantity <= 0) {
      return 'Out of Stock';
    } else if (quantity <= minimumQuantity) {
      return 'Low Stock';
    } else {
      return 'In Stock';
    }
  }
}
