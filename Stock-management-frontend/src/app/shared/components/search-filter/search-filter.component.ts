import { CommonModule } from '@angular/common';
import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

@Component({
  selector: 'app-search-filter',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './search-filter.component.html',
  styleUrls: ['./search-filter.component.css'],
})
export class SearchFilterComponent implements OnInit {
  @Input() placeholder = 'Search...';
  @Input() showCategoryFilter = false;
  @Input() categories: { id?: number; name: string }[] = [];
  @Input() selectedCategoryId: number | null = null;

  @Output() searchChange = new EventEmitter<string>();
  @Output() categoryChange = new EventEmitter<number | null>();

  searchControl = new FormControl('');

  ngOnInit(): void {
    // Debug log
    console.log('SearchFilterComponent initialized');
    
    // Debounce search input to avoid too many API calls
    this.searchControl.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged()
      )
      .subscribe(value => {
        console.log('Search value changed:', value); // Debug log
        this.searchChange.emit(value || '');
      });
  }

  onCategoryChange(event: Event): void {
    const target = event.target as HTMLSelectElement;
    const categoryId = target.value ? +target.value : null;
    console.log('Category changed:', categoryId); // Debug log
    this.categoryChange.emit(categoryId);
  }

  clearSearch(): void {
    console.log('Clearing search'); // Debug log
    this.searchControl.setValue('');
  }
}
