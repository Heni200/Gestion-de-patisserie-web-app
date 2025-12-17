import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SupplierService } from '@app/core/services/supplier.service';
import { Supplier } from '@app/core/models/supplier.model';

@Component({
  selector: 'app-supplier-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './supplier-form.component.html',
  styleUrls: ['./supplier-form.component.css'],
})
export class SupplierFormComponent implements OnInit {
  form!: FormGroup;
  id?: number;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly supplierService: SupplierService,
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
      this.supplierService.findById(this.id).subscribe((s: Supplier) => {
        this.form.patchValue(s);
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const payload: Supplier = this.form.value;

    const obs = this.id
      ? this.supplierService.update(this.id, payload)
      : this.supplierService.create(payload);

    obs.subscribe(() => this.router.navigate(['/suppliers/list']));
  }
}


