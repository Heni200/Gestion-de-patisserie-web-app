import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RawMaterial, PageResponse } from '@app/core/models/raw-material.model';
import { RawMaterialService } from '@app/core/services/raw-material.service';
import { PaginationComponent } from '@app/shared/components/pagination/pagination.component';
import { SearchFilterComponent } from '@app/shared/components/search-filter/search-filter.component';

@Component({
  selector: 'app-raw-materials-list',
  standalone: true,
  imports: [CommonModule, RouterLink, PaginationComponent, SearchFilterComponent],
  templateUrl: './raw-materials-list.component.html',
  styleUrls: ['./raw-materials-list.component.css'],
})
export class RawMaterialsListComponent implements OnInit {
  rawMaterials: RawMaterial[] = [];
  loading = false;
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  searchKeyword = '';

  constructor(private readonly rawMaterialService: RawMaterialService) {}

  ngOnInit(): void {
    this.fetch();
  }

  fetch(): void {
    this.loading = true;
    this.rawMaterialService.findAll(this.currentPage, this.pageSize, this.searchKeyword).subscribe({
      next: (response: PageResponse<RawMaterial>) => {
        this.rawMaterials = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
      },
      complete: () => (this.loading = false),
    });
  }

  onDelete(id?: number): void {
    if (!id) return;
    this.rawMaterialService.delete(id).subscribe(() => this.fetch());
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
}


