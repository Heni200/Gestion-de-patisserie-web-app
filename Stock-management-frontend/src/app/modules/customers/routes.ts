import { Routes } from '@angular/router';
import { CustomersListComponent } from '@modules/customers/pages/customers-list/customers-list.component';
import { CustomerFormComponent } from '@modules/customers/pages/customer-form/customer-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: CustomersListComponent },
  { path: 'new', component: CustomerFormComponent },
  { path: ':id/edit', component: CustomerFormComponent },
];


