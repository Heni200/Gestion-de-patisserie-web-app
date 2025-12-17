import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '@app/core/auth/services/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  console.log('AuthGuard: Checking authentication...');
  console.log('AuthGuard: Token exists:', !!auth.getToken());
  console.log('AuthGuard: Is authenticated:', auth.isAuthenticated());

  if (auth.isAuthenticated()) {
    console.log('AuthGuard: User is authenticated, allowing access');
    return true;
  }

  console.log('AuthGuard: User not authenticated, redirecting to sign-in');
  router.navigate(['/auth/sign-in']);
  return false;
};


