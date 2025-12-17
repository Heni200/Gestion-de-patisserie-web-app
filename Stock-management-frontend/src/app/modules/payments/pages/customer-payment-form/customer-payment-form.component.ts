import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { PaymentService } from '../../../../core/services/payment.service';
import { CustomerService } from '../../../../core/services/customer.service';
import { Customer } from '../../../../core/models/customer.model';
import { NotificationService } from '@app/shared/services/notification.service';

@Component({
  selector: 'app-customer-payment-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './customer-payment-form.component.html',
  styleUrls: ['./customer-payment-form.component.css']
})
export class CustomerPaymentFormComponent implements OnInit {
  paymentForm!: FormGroup;
  customers: Customer[] = [];
  loading = false;
  submitting = false;
  selectedCustomerId?: number;

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private customerService: CustomerService,
    private notificationService: NotificationService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadCustomers();
    
    // Check if customerId is passed as query param
    this.route.queryParams.subscribe(params => {
      if (params['customerId']) {
        this.selectedCustomerId = +params['customerId'];
        this.paymentForm.patchValue({ customerId: this.selectedCustomerId });
      }
    });
  }

  initForm(): void {
    const today = new Date().toISOString().split('T')[0];

    this.paymentForm = this.fb.group({
      customerId: [null, Validators.required],
      amount: [null, [Validators.required, Validators.min(0.01)]],
      paymentDate: [today, Validators.required],
      notes: ['']
    });
  }

  loadCustomers(): void {
    this.loading = true;
    this.customerService.findAll(0, 1000).subscribe({
      next: (response) => {
        this.customers = response.content;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading customers:', error);
        this.notificationService.error('Failed to load customers');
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

    this.paymentService.createCustomerPayment(payment).subscribe({
      next: () => {
        this.notificationService.success('Payment added successfully');
        this.router.navigate(['/payments/customer-balances']);
      },
      error: (error) => {
        console.error('Error creating payment:', error);
        this.notificationService.error('Failed to add payment');
        this.submitting = false;
      }
    });
  }

  onCancel(): void {
    this.router.navigate(['/payments/customer-balances']);
  }

  getCustomerBalance(customerId: number): number {
    const customer = this.customers.find(c => c.id === customerId);
    return customer?.balance || 0;
  }
}

