import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { SaleService } from '../../../../core/services/sale.service';
import { Sale } from '../../../../core/models/sale.model';

@Component({
  selector: 'app-sale-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './sale-detail.component.html',
  styleUrls: ['./sale-detail.component.css']
})
export class SaleDetailComponent implements OnInit {
  sale: Sale | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private saleService: SaleService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const id = params['id'];
      if (id) {
        this.loadSale(+id);
      }
    });
  }

  loadSale(id: number): void {
    this.loading = true;
    this.saleService.findById(id).subscribe({
      next: (sale) => {
        this.sale = sale;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading sale:', error);
        this.loading = false;
        this.router.navigate(['/sales/list']);
      }
    });
  }

  onEdit(): void {
    if (this.sale?.id) {
      this.router.navigate(['/sales', this.sale.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/sales/list']);
  }
}
