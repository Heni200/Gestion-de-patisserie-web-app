import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Purchase, PurchaseItem } from '@app/core/models/purchase.model';
import { PurchaseService } from '@app/core/services/purchase.service';
import { SupplierService } from '@app/core/services/supplier.service';
import { RawMaterialService } from '@app/core/services/raw-material.service';

@Component({
  selector: 'app-purchase-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './purchase-form.component.html',
  styleUrls: ['./purchase-form.component.css'],
})
export class PurchaseFormComponent implements OnInit {
  form!: FormGroup;
  id?: number;
  isEditMode = false;
  suppliers: { id: number; name: string }[] = [];
  materials: { id: number; name: string }[] = [];

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly purchaseService: PurchaseService,
    private readonly supplierService: SupplierService,
    private readonly rawMaterialService: RawMaterialService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      supplierId: [null, Validators.required],
      purchaseItems: this.fb.array([]),
    });

    // Load suppliers and raw materials
    this.supplierService.findAllNoPagination().subscribe((sup) => {
      this.suppliers = sup.map((s) => ({ id: s.id!, name: s.name }));
    });
    this.rawMaterialService.findAllNoPagination().subscribe((m) => {
      this.materials = m.map((x) => ({ id: x.id!, name: x.name }));
    });

    // Check if we're in edit mode
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.isEditMode = true;
      this.loadPurchase(this.id);
    } else {
      // Start with one line for new purchase
      this.addItem();
    }
  }

  get items(): FormArray {
    return this.form.get('purchaseItems') as FormArray;
  }

  addItem(): void {
    this.items.push(
      this.fb.group({
        rawMaterialId: [null, Validators.required],
        quantity: [1, [Validators.required, Validators.min(0.01)]],
        unitPrice: [0, [Validators.required, Validators.min(0.01)]],
      }),
    );
  }

  removeItem(index: number): void {
    this.items.removeAt(index);
  }

  getTotal(): number {
    return this.items.controls.reduce((sum, ctrl) => {
      const q = Number(ctrl.get('quantity')?.value || 0);
      const p = Number(ctrl.get('unitPrice')?.value || 0);
      return sum + q * p;
    }, 0);
  }

  loadPurchase(id: number): void {
    this.purchaseService.findById(id).subscribe({
      next: (purchase) => {
        this.form.patchValue({
          supplierId: purchase.supplierId
        });

        // Clear existing items and add loaded items
        this.items.clear();
        if (purchase.purchaseItems && purchase.purchaseItems.length > 0) {
          purchase.purchaseItems.forEach(item => {
            const purchaseItem = this.fb.group({
              rawMaterialId: [item.rawMaterialId, Validators.required],
              quantity: [item.quantity, [Validators.required, Validators.min(0.01)]],
              unitPrice: [item.unitPrice, [Validators.required, Validators.min(0.01)]]
            });
            this.items.push(purchaseItem);
          });
        } else {
          this.addItem();
        }
      },
      error: (error) => {
        console.error('Error loading purchase:', error);
        alert('Erreur lors du chargement de l\'achat');
        this.router.navigate(['/purchases/list']);
      }
    });
  }

  onSubmit(): void {
    console.log('Form submitted');
    console.log('Form valid:', this.form.valid);
    console.log('Form value:', this.form.value);

    if (this.form.invalid) {
      console.log('Form is invalid');
      return;
    }

    const payload: Purchase = this.form.value as Purchase;
    console.log('Payload:', payload);

    if (this.isEditMode && this.id) {
      this.purchaseService.update(this.id, payload).subscribe({
        next: (response) => {
          console.log('Purchase updated successfully:', response);
          this.router.navigate(['/purchases/list']);
        },
        error: (error) => {
          console.error('Error updating purchase:', error);
          alert('Erreur lors de la modification de l\'achat: ' + (error.error?.message || error.message));
        }
      });
    } else {
      this.purchaseService.create(payload).subscribe({
        next: (response) => {
          console.log('Purchase created successfully:', response);
          this.router.navigate(['/purchases/list']);
        },
        error: (error) => {
          console.error('Error creating purchase:', error);
          alert('Erreur lors de la création de l\'achat: ' + (error.error?.message || error.message));
        }
      });
    }
  }
}


