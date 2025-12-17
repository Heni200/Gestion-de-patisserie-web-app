import { Routes } from '@angular/router';
import { AuthComponent } from '@modules/auth/auth.component';
import { SignInComponent } from '@modules/auth/pages/sign-in/sign-in.component';
import { SignUpComponent } from '@modules/auth/pages/sign-up/sign-up.component';
import { ForgotPasswordComponent } from '@modules/auth/pages/forgot-password/forgot-password.component';
import { NewPasswordComponent } from '@modules/auth/pages/new-password/new-password.component';
import { TwoStepsComponent } from '@modules/auth/pages/two-steps/two-steps.component';

export const routes: Routes = [
  {
    path: '',
    component: AuthComponent,
    children: [
      { path: '', redirectTo: 'sign-in', pathMatch: 'full' },
      { path: 'sign-in', component: SignInComponent, data: { returnUrl: window.location.pathname } },
      { path: 'sign-up', component: SignUpComponent },
      { path: 'forgot-password', component: ForgotPasswordComponent },
      { path: 'new-password', component: NewPasswordComponent },
      { path: 'two-steps', component: TwoStepsComponent },
      { path: '**', redirectTo: 'sign-in', pathMatch: 'full' },
    ],
  },
];
