import { Routes } from '@angular/router';
import { SuppliersListComponent } from '@modules/suppliers/pages/suppliers-list/suppliers-list.component';
import { SupplierFormComponent } from '@modules/suppliers/pages/supplier-form/supplier-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: SuppliersListComponent },
  { path: 'new', component: SupplierFormComponent },
  { path: ':id/edit', component: SupplierFormComponent },
];


