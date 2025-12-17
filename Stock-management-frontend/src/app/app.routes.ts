import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadChildren: () => import('./layouts/routes').then((m) => m.routes),
    canActivate: [() => import('@app/core/auth/guards/auth.guard').then(m => m.authGuard)],
  },
  {
    path: 'auth',
    loadChildren: () => import('@modules/auth/routes').then((m) => m.routes),
  },
  {
    path: 'errors',
    loadChildren: () => import('@modules/error/routes').then((m) => m.routes),
  },
  { path: '**', redirectTo: 'errors/404' },
];
