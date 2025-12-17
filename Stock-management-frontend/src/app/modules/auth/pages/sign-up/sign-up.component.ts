import { Component, OnInit } from '@angular/core';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AngularSvgIconModule } from 'angular-svg-icon';
import { ButtonComponent } from '@shared/components/button/button.component';
import { AuthService, RegisterRequest } from '@app/core/auth/services/auth.service';
import { ToastService } from '@app/core/services/commons/toast.service';

@Component({
  selector: 'app-sign-up',
  templateUrl: './sign-up.component.html',
  styleUrls: ['./sign-up.component.css'],
  imports: [FormsModule, ReactiveFormsModule, RouterLink, AngularSvgIconModule, ButtonComponent],
})
export class SignUpComponent implements OnInit {
  form!: FormGroup;
  submitted = false;

  constructor(private readonly fb: FormBuilder, private readonly auth: AuthService, private readonly toast: ToastService) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      firstname: ['', Validators.required],
      lastname: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required],
      accept: [false, Validators.requiredTrue],
    });
  }

  onSubmit() {
    this.submitted = true;
    if (this.form.invalid || this.form.value.password !== this.form.value.confirmPassword) {
      if (this.form.value.password !== this.form.value.confirmPassword) {
        this.toast.error('Les mots de passe ne correspondent pas');
      }
      return;
    }
    const payload: RegisterRequest = {
      firstname: this.form.value.firstname,
      lastname: this.form.value.lastname,
      email: this.form.value.email,
      password: this.form.value.password,
    };
    this.auth.signUp(payload).subscribe({
      next: () => this.toast.success('Compte créé. Vérifiez votre email si nécessaire.'),
      error: () => this.toast.error('Inscription échouée'),
    });
  }
}
