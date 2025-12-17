import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CustomerService } from '@app/core/services/customer.service';
import { Customer } from '@app/core/models/customer.model';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './customer-form.component.html',
  styleUrls: ['./customer-form.component.css'],
})
export class CustomerFormComponent implements OnInit {
  form!: FormGroup;
  id?: number;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly customerService: CustomerService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      phone: [''],
      address: [''],
      city: [''],
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.customerService.findById(this.id).subscribe((c: Customer) => {
        this.form.patchValue({
          name: c.name,
          phone: c.phone,
          address: c.address,
          city: c.city,
        });
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const payload: Customer = this.form.value;

    const obs = this.id
      ? this.customerService.update(this.id, payload)
      : this.customerService.create(payload);

    obs.subscribe(() => this.router.navigate(['/customers/list']));
  }
}


