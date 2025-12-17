import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { PaymentService } from '../../../../core/services/payment.service';
import { SupplierService } from '../../../../core/services/supplier.service';
import { Supplier } from '../../../../core/models/supplier.model';
import { NotificationService } from '@app/shared/services/notification.service';

@Component({
  selector: 'app-supplier-payment-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './supplier-payment-form.component.html',
  styleUrls: ['./supplier-payment-form.component.css']
})
export class SupplierPaymentFormComponent implements OnInit {
  paymentForm!: FormGroup;
  suppliers: Supplier[] = [];
  loading = false;
  submitting = false;
  selectedSupplierId?: number;

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private supplierService: SupplierService,
    private notificationService: NotificationService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadSuppliers();
    
    // Check if supplierId is passed as query param
    this.route.queryParams.subscribe(params => {
      if (params['supplierId']) {
        this.selectedSupplierId = +params['supplierId'];
        this.paymentForm.patchValue({ supplierId: this.selectedSupplierId });
      }
    });
  }

  initForm(): void {
    const today = new Date().toISOString().split('T')[0];

    this.paymentForm = this.fb.group({
      supplierId: [null, Validators.required],
      amount: [null, [Validators.required, Validators.min(0.01)]],
      paymentDate: [today, Validators.required],
      notes: ['']
    });
  }

  loadSuppliers(): void {
    this.loading = true;
    this.supplierService.findAll(0, 1000).subscribe({
      next: (response) => {
        this.suppliers = response.content;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading suppliers:', error);
        this.notificationService.error('Failed to load suppliers');
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }

    this.submitting = true;
    const payment = this.paymentForm.value;

    this.paymentService.createSupplierPayment(payment).subscribe({
      next: () => {
        this.notificationService.success('Payment added successfully');
        this.router.navigate(['/payments/supplier-balances']);
      },
      error: (error) => {
        console.error('Error creating payment:', error);
        this.notificationService.error('Failed to add payment');
        this.submitting = false;
      }
    });
  }

  onCancel(): void {
    this.router.navigate(['/payments/supplier-balances']);
  }

  getSupplierBalance(supplierId: number): number {
    const supplier = this.suppliers.find(s => s.id === supplierId);
    return supplier?.balance || 0;
  }
}

