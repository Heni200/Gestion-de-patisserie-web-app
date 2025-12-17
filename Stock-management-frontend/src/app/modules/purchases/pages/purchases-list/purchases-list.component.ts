import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Purchase, PageResponse } from '@app/core/models/purchase.model';
import { PurchaseService } from '@app/core/services/purchase.service';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';
import { NotificationService } from '@app/shared/services/notification.service';

@Component({
  selector: 'app-purchases-list',
  standalone: true,
  imports: [CommonModule, RouterLink, PaginationComponent, SearchFilterComponent],
  templateUrl: './purchases-list.component.html',
  styleUrls: ['./purchases-list.component.css'],
})
export class PurchasesListComponent implements OnInit {
  purchases: Purchase[] = [];
  loading = false;
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';

  constructor(
    private readonly purchaseService: PurchaseService,
    private readonly notification: NotificationService,
  ) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.loading = true;
    this.purchaseService.findAll(this.currentPage, this.pageSize, this.searchKeyword).subscribe({
      next: (res: PageResponse<Purchase>) => {
        this.purchases = res.content;
        this.totalElements = res.totalElements;
        this.totalPages = res.totalPages;
      },
      complete: () => (this.loading = false),
    });
  }

  onPageChange(page: number): void {
    this.currentPage = page;
    this.fetch();
  }

  onPageSizeChange(size: number): void {
    this.currentPage = 0;
    this.pageSize = size;
    this.fetch();
  }

  onSearchChange(keyword: string): void {
    this.searchKeyword = keyword;
    this.currentPage = 0;
    this.fetch();
  }
}


