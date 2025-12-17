import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductionService } from '@app/core/services/production.service';
import { ProductionEntry, PageResponse } from '@app/core/models/production.model';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';
import { ConfirmDialogComponent } from '@app/shared/components/confirm-dialog/confirm-dialog.component';
import { NotificationService } from '@app/shared/services/notification.service';

@Component({
  selector: 'app-production-list',
  standalone: true,
  imports: [CommonModule, RouterLink, PaginationComponent, SearchFilterComponent, ConfirmDialogComponent],
  templateUrl: './production-list.component.html',
  styleUrls: ['./production-list.component.css'],
})
export class ProductionListComponent implements OnInit {
  entries: ProductionEntry[] = [];
  loading = false;
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';
  
  // Confirmation dialog
  showDeleteDialog = false;
  itemToDelete: ProductionEntry | null = null;

  constructor(
    private readonly productionService: ProductionService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.loading = true;
    console.log('Fetching production entries...');
    console.log('Page:', this.currentPage, 'Size:', this.pageSize, 'Keyword:', this.searchKeyword);
    
    this.productionService.findAll(this.currentPage, this.pageSize, 'productionDate', 'desc', this.searchKeyword).subscribe({
      next: (response: PageResponse<ProductionEntry>) => {
        console.log('Production response received:', response);
        this.entries = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        console.log('Entries loaded:', this.entries.length);
      },
      error: (error: any) => {
        console.error('Error fetching production entries:', error);
        console.error('Error details:', {
          status: error.status,
          statusText: error.statusText,
          message: error.message,
          error: error.error
        });
        this.notificationService.error(`Error loading production entries: ${error.status} ${error.statusText}`);
      },
      complete: () => {
        this.loading = false;
        console.log('Fetch completed');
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
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.fetch();
  }

  onDelete(entry: ProductionEntry): void {
    this.itemToDelete = entry;
    this.showDeleteDialog = true;
  }

  confirmDelete(): void {
    if (!this.itemToDelete?.id) return;
    
    this.productionService.delete(this.itemToDelete.id).subscribe({
      next: () => {
        this.notificationService.success('Production entry deleted successfully');
        this.fetch();
        this.closeDeleteDialog();
      },
      error: (error: any) => {
        console.error('Error deleting production entry:', error);
        this.notificationService.error('Error deleting production entry');
        this.closeDeleteDialog();
      }
    });
  }

  closeDeleteDialog(): void {
    this.showDeleteDialog = false;
    this.itemToDelete = null;
  }
}


