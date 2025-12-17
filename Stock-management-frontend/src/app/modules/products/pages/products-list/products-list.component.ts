import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductService } from '@app/core/services/product.service';
import { Product, PageResponse } from '@app/core/models/product.model';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';
import { CategoryService } from '@app/core/services/category.service';
import { Category } from '@app/core/models/category.model';

@Component({
  selector: 'app-products-list',
  standalone: true,
  imports: [CommonModule, RouterLink, PaginationComponent, SearchFilterComponent],
  templateUrl: './products-list.component.html',
  styleUrls: ['./products-list.component.css'],
})
export class ProductsListComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';
  selectedCategoryId: number | null = null;
  categories: Category[] = [];

  constructor(
    private readonly productService: ProductService,
    private readonly categoryService: CategoryService
  ) {}

  ngOnInit(): void {
    this.fetch();
    this.loadCategories();
  }

  fetch(): void {
    this.loading = true;
    this.productService.findAll(this.currentPage, this.pageSize, this.searchKeyword, this.selectedCategoryId || undefined).subscribe({
      next: (response: PageResponse<Product>) => {
        this.products = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
      },
      complete: () => (this.loading = false),
    });
  }

  onDelete(id?: number): void {
    if (!id) return;
    this.productService.delete(id).subscribe(() => this.fetch());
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

  getPageNumbers(): number[] {
    const pages: number[] = [];
    const start = Math.max(0, this.currentPage - 2);
    const end = Math.min(this.totalPages - 1, this.currentPage + 2);
    
    for (let i = start; i <= end; i++) {
      pages.push(i);
    }
    return pages;
  }

  getStartItem(): number {
    return this.currentPage * this.pageSize + 1;
  }

  getEndItem(): number {
    return Math.min((this.currentPage + 1) * this.pageSize, this.totalElements);
  }

  onSearchChange(keyword: string): void {
    console.log('Products: Search keyword changed:', keyword); // Debug log
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.fetch();
  }

  onCategoryChange(categoryId: number | null): void {
    this.selectedCategoryId = categoryId;
    this.currentPage = 0;
    this.fetch();
  }

  private loadCategories(): void {
    this.categoryService.findAllNoPagination().subscribe({
      next: (categories) => (this.categories = categories),
    });
  }
}


