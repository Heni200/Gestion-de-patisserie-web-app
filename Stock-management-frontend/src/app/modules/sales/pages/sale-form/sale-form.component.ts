import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormArray, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterModule } from '@angular/router';
import { SaleService } from '../../../../core/services/sale.service';
import { CustomerService } from '../../../../core/services/customer.service';
import { ProductService } from '../../../../core/services/product.service';
import { NotificationService } from '../../../../shared/services/notification.service';
import { Customer } from '../../../../core/models/customer.model';
import { Product } from '../../../../core/models/product.model';
import { CreateSaleRequest } from '../../../../core/models/create-sale-request.model';

@Component({
  selector: 'app-sale-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './sale-form.component.html',
  styleUrls: ['./sale-form.component.css']
})
export class SaleFormComponent implements OnInit {
  form!: FormGroup;
  customers: Customer[] = [];
  products: Product[] = [];
  isEditMode = false;
  saleId?: number;

  constructor(
    private fb: FormBuilder,
    private saleService: SaleService,
    private customerService: CustomerService,
    private productService: ProductService,
    private router: Router,
    private route: ActivatedRoute,
    private notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      customerId: [null, Validators.required],
      saleItems: this.fb.array([])
    });

    this.loadCustomers();
    this.loadProducts();
    this.addSaleItem();

    this.route.params.subscribe(params => {
      const id = params['id'];
      if (id) {
        this.isEditMode = true;
        this.saleId = +id;
        this.loadSale(+id);
      }
    });
  }

  get saleItems(): FormArray {
    return this.form.get('saleItems') as FormArray;
  }

  addSaleItem(): void {
    const saleItem = this.fb.group({
      productId: [null, Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      unitPrice: [0, [Validators.required, Validators.min(0)]]
    });

    // Auto-fill unit price when product is selected
    saleItem.get('productId')?.valueChanges.subscribe(productId => {
      const product = this.products.find(p => p.id === productId);
      if (product) {
        saleItem.get('unitPrice')?.setValue(product.price);
      }
    });

    this.saleItems.push(saleItem);
  }

  removeSaleItem(index: number): void {
    if (this.saleItems.length > 1) {
      this.saleItems.removeAt(index);
    }
  }

  loadCustomers(): void {
    this.customerService.findAllNoPagination().subscribe({
      next: (customers) => {
        this.customers = customers;
      },
      error: (error) => {
        console.error('Error loading customers:', error);
        this.notificationService.error('Error loading customers');
      }
    });
  }

  loadProducts(): void {
    this.productService.findAllNoPagination().subscribe({
      next: (products) => {
        this.products = products;
      },
      error: (error) => {
        console.error('Error loading products:', error);
        this.notificationService.error('Error loading products');
      }
    });
  }

  loadSale(id: number): void {
    this.saleService.findById(id).subscribe({
      next: (sale) => {
        this.form.patchValue({
          customerId: sale.customer?.id
        });

        // Clear existing items and add loaded items
        this.saleItems.clear();
        if (sale.saleItems && sale.saleItems.length > 0) {
          sale.saleItems.forEach(item => {
            const saleItem = this.fb.group({
              productId: [item.product?.id, Validators.required],
              quantity: [item.quantity, [Validators.required, Validators.min(1)]],
              unitPrice: [item.unitPrice, [Validators.required, Validators.min(0)]]
            });
            this.saleItems.push(saleItem);
          });
        } else {
          this.addSaleItem();
        }
      },
      error: (error) => {
        console.error('Error loading sale:', error);
        this.notificationService.error('Error loading sale');
        this.router.navigate(['/sales/list']);
      }
    });
  }

  calculateTotal(): number {
    return this.saleItems.controls.reduce((total, control) => {
      const quantity = control.get('quantity')?.value || 0;
      const unitPrice = control.get('unitPrice')?.value || 0;
      return total + (quantity * unitPrice);
    }, 0);
  }

  onSubmit(): void {
    if (this.form.valid) {
      const formValue = this.form.value;
      const totalAmount = this.calculateTotal();

      const request: CreateSaleRequest = {
        customerId: formValue.customerId,
        totalAmount: totalAmount,
        saleItems: formValue.saleItems.map((item: any) => ({
          productId: item.productId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          totalPrice: item.quantity * item.unitPrice
        }))
      };

      if (this.isEditMode && this.saleId) {
        this.saleService.update(this.saleId, request).subscribe({
          next: () => {
            this.notificationService.success('Sale updated successfully');
            this.router.navigate(['/sales/list']);
          },
          error: (error) => {
            console.error('Error updating sale:', error);
            this.notificationService.error('Error updating sale');
          }
        });
      } else {
        this.saleService.create(request).subscribe({
          next: () => {
            this.notificationService.success('Sale created successfully');
            this.router.navigate(['/sales/list']);
          },
          error: (error) => {
            console.error('Error creating sale:', error);
            this.notificationService.error('Error creating sale');
          }
        });
      }
    } else {
      this.notificationService.error('Please fill in all required fields');
    }
  }

  onCancel(): void {
    this.router.navigate(['/sales/list']);
  }
}
