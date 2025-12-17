import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RawMaterialStock, PageResponse } from '@app/core/models/raw-material-stock.model';
import { RawMaterialStockService } from '@app/core/services/raw-material-stock.service';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';

@Component({
  selector: 'app-raw-material-stock-list',
  standalone: true,
  imports: [CommonModule, PaginationComponent, SearchFilterComponent],
  templateUrl: './raw-material-stock-list.component.html',
  styleUrls: ['./raw-material-stock-list.component.css'],
})
export class RawMaterialStockListComponent implements OnInit {
  stocks: RawMaterialStock[] = [];
  loading = false;
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';

  constructor(private readonly stockService: RawMaterialStockService) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.loading = true;
    this.stockService.findAll(this.currentPage, this.pageSize, this.searchKeyword).subscribe({
      next: (res: PageResponse<RawMaterialStock>) => {
        this.stocks = res.content;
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


