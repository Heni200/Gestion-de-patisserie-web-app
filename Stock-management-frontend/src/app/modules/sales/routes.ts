import { Routes } from '@angular/router';
import { SalesListComponent } from './pages/sales-list/sales-list.component';
import { SaleFormComponent } from './pages/sale-form/sale-form.component';
import { SaleDetailComponent } from './pages/sale-detail/sale-detail.component';

export const routes: Routes = [
  { path: 'list', component: SalesListComponent },
  { path: 'new', component: SaleFormComponent },
  { path: ':id/edit', component: SaleFormComponent },
  { path: ':id', component: SaleDetailComponent },
  { path: '', redirectTo: 'list', pathMatch: 'full' }
];
