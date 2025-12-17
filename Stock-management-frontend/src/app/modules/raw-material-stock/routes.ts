import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'list',
    loadComponent: () => import('./pages/raw-material-stock-list/raw-material-stock-list.component').then(m => m.RawMaterialStockListComponent),
  },
  { path: '', redirectTo: 'list', pathMatch: 'full' },
];


