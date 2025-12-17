import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Purchase } from '@app/core/models/purchase.model';
import { PurchaseService } from '@app/core/services/purchase.service';

@Component({
  selector: 'app-purchase-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './purchase-detail.component.html',
  styleUrls: ['./purchase-detail.component.css'],
})
export class PurchaseDetailComponent implements OnInit {
  purchase?: Purchase;
  loading = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly purchaseService: PurchaseService,
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    const id = idParam ? Number(idParam) : undefined;
    if (id) {
      this.fetch(id);
    }
  }

  private fetch(id: number): void {
    this.loading = true;
    this.purchaseService.findById(id).subscribe({
      next: (res) => {
        this.purchase = res;
      },
      complete: () => (this.loading = false),
    });
  }

}


