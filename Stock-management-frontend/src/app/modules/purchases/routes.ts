import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'list',
    loadComponent: () => import('./pages/purchases-list/purchases-list.component').then(m => m.PurchasesListComponent),
  },
  {
    path: 'new',
    loadComponent: () => import('./pages/purchase-form/purchase-form.component').then(m => m.PurchaseFormComponent),
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./pages/purchase-form/purchase-form.component').then(m => m.PurchaseFormComponent),
  },
  {
    path: ':id',
    loadComponent: () => import('./pages/purchase-detail/purchase-detail.component').then(m => m.PurchaseDetailComponent),
  },
  { path: '', redirectTo: 'list', pathMatch: 'full' },
];


