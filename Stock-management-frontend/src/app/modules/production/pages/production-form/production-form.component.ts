import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormArray, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { ProductionService } from '@app/core/services/production.service';
import { CreateProductionEntry, ProductionEntry } from '@app/core/models/production.model';
import { ProductService } from '@app/core/services/product.service';
import { Product } from '@app/core/models/product.model';
import { RawMaterialService } from '@app/core/services/raw-material.service';
import { RawMaterial } from '@app/core/models/raw-material.model';
import { NotificationService } from '@app/shared/services/notification.service';

@Component({
  selector: 'app-production-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './production-form.component.html',
  styleUrls: ['./production-form.component.css'],
})
export class ProductionFormComponent implements OnInit {
  form!: FormGroup;
  products: Product[] = [];
  rawMaterials: RawMaterial[] = [];
  isEditMode = false;
  productionId?: number;

  constructor(
    private readonly fb: FormBuilder,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly productionService: ProductionService,
    private readonly productService: ProductService,
    private readonly rawMaterialService: RawMaterialService,
    private readonly notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      productId: [null, Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      productionDate: [''],
      rawMaterialsUsed: this.fb.array([]),
    });

    this.productService.findAllNoPagination().subscribe((res) => {
      this.products = res;
      console.log('Products loaded:', this.products);
    });

    this.rawMaterialService.findAllNoPagination().subscribe({
      next: (res) => {
        this.rawMaterials = res;
        console.log('Raw materials loaded:', this.rawMaterials);
      },
      error: (error) => {
        console.error('Error loading raw materials:', error);
      }
    });

    // Check if we're in edit mode
    this.route.params.subscribe(params => {
      const id = params['id'];
      if (id) {
        this.isEditMode = true;
        this.productionId = +id;
        this.loadProductionEntry(+id);
      }
    });
  }

  get rawMaterialsUsedArray(): FormArray {
    return this.form.get('rawMaterialsUsed') as FormArray;
  }

  addRawMaterial(): void {
    const rawMaterialGroup = this.fb.group({
      rawMaterialId: [null, Validators.required],
      quantityUsed: [0, [Validators.required, Validators.min(0.01)]],
    });
    this.rawMaterialsUsedArray.push(rawMaterialGroup);
    console.log('Raw material added. Total count:', this.rawMaterialsUsedArray.length);
    console.log('Current form value:', this.form.value);
  }

  removeRawMaterial(index: number): void {
    this.rawMaterialsUsedArray.removeAt(index);
  }

  private loadProductionEntry(id: number): void {
    this.productionService.findById(id).subscribe({
      next: (production: ProductionEntry) => {
        this.form.patchValue({
          productId: production.productId,
          quantity: production.quantity,
          productionDate: production.productionDate ? new Date(production.productionDate).toISOString().slice(0, 16) : '',
        });

        // Charger les matières premières utilisées
        if (production.rawMaterialsUsed && production.rawMaterialsUsed.length > 0) {
          production.rawMaterialsUsed.forEach(rm => {
            const rawMaterialGroup = this.fb.group({
              rawMaterialId: [rm.rawMaterialId, Validators.required],
              quantityUsed: [rm.quantityUsed, [Validators.required, Validators.min(0.01)]],
            });
            this.rawMaterialsUsedArray.push(rawMaterialGroup);
          });
        }
      },
      error: (error: any) => {
        console.error('Error loading production entry:', error);
        this.notificationService.error('Error loading production entry');
      }
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      console.log('Form is invalid:', this.form.errors);
      console.log('Form controls:', this.form.controls);
      return;
    }

    const formValue = this.form.value;
    console.log('Form value:', formValue);
    console.log('Raw materials used from form:', formValue.rawMaterialsUsed);

    // Préparer le payload
    const payload: CreateProductionEntry = {
      productId: parseInt(formValue.productId),
      quantity: parseInt(formValue.quantity),
      productionDate: formValue.productionDate ? new Date(formValue.productionDate).toISOString() : undefined,
    };

    // Ajouter les matières premières seulement si elles sont spécifiées
    if (formValue.rawMaterialsUsed && formValue.rawMaterialsUsed.length > 0) {
      payload.rawMaterialsUsed = formValue.rawMaterialsUsed.map((rm: any) => ({
        rawMaterialId: parseInt(rm.rawMaterialId),
        quantityUsed: parseFloat(rm.quantityUsed)
      }));
      console.log('Raw materials mapped:', payload.rawMaterialsUsed);
    } else {
      console.log('No raw materials to add');
    }

    console.log('Final payload to send:', JSON.stringify(payload, null, 2));

    if (this.isEditMode && this.productionId) {
      // Update existing production entry
      this.productionService.update(this.productionId, payload).subscribe({
        next: () => {
          this.notificationService.success('Production entry updated successfully');
          this.router.navigate(['/production/list']);
        },
        error: (error: any) => {
          console.error('Error updating production entry:', error);
          const errorMsg = error.error?.message || error.message || 'Unknown error';
          this.notificationService.error(`Error updating production: ${errorMsg}`);
        }
      });
    } else {
      // Create new production entry
      this.productionService.create(payload).subscribe({
        next: () => {
          this.notificationService.success('Production created successfully. Raw materials stock updated.');
          this.router.navigate(['/production/list']);
        },
        error: (error: any) => {
          console.error('Error creating production entry:', error);
          const errorMsg = error.error?.message || error.message || 'Unknown error';
          this.notificationService.error(`Error creating production: ${errorMsg}`);
        }
      });
    }
  }
}


