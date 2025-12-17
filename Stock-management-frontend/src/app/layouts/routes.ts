import { Routes } from '@angular/router';
import { MainLayoutComponent } from '@layouts/main-layout/main-layout.component';

export const routes: Routes = [
  {
    path: 'dashboard',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/dashboard/routes').then((m) => m.routes),
  },

  {
    path: 'products',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/products/routes').then((m) => m.routes),
  },
  {
    path: 'categories',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/categories/routes').then((m) => m.routes),
  },
  {
    path: 'suppliers',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/suppliers/routes').then((m) => m.routes),
  },
  {
    path: 'customers',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/customers/routes').then((m) => m.routes),
  },
  {
    path: 'raw-materials',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/raw-materials/routes').then((m) => m.routes),
  },
  {
    path: 'production',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/production/routes').then((m) => m.routes),
  },
  {
    path: 'purchases',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/purchases/routes').then((m) => m.routes),
  },
  {
    path: 'raw-material-stock',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/raw-material-stock/routes').then((m) => m.routes),
  },
  {
    path: 'sales',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/sales/routes').then((m) => m.routes),
  },
  {
    path: 'product-stock',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/product-stock/routes').then((m) => m.routes),
  },
  {
    path: 'payments',
    component: MainLayoutComponent,
    loadChildren: () => import('@modules/payments/routes').then((m) => m.PAYMENTS_ROUTES),
  },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
];
