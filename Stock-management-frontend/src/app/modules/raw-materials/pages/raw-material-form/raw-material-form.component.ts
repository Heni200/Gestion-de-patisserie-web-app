import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RawMaterialService } from '@app/core/services/raw-material.service';
import { RawMaterial } from '@app/core/models/raw-material.model';

@Component({
  selector: 'app-raw-material-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './raw-material-form.component.html',
  styleUrls: ['./raw-material-form.component.css'],
})
export class RawMaterialFormComponent implements OnInit {
  form!: FormGroup;
  id?: number;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly rawMaterialService: RawMaterialService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      unitPrice: [null, [Validators.required, Validators.min(0.01)]],
      unit: [''],
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.rawMaterialService.findById(this.id).subscribe((r: RawMaterial) => {
        this.form.patchValue(r);
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const payload: RawMaterial = this.form.value;

    const obs = this.id
      ? this.rawMaterialService.update(this.id, payload)
      : this.rawMaterialService.create(payload);

    obs.subscribe(() => this.router.navigate(['/raw-materials/list']));
  }
}


