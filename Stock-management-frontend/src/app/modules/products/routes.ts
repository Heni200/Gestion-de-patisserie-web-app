import { Routes } from '@angular/router';
import { ProductsListComponent } from '@modules/products/pages/products-list/products-list.component';
import { ProductFormComponent } from '@modules/products/pages/product-form/product-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: ProductsListComponent },
  { path: 'new', component: ProductFormComponent },
  { path: ':id/edit', component: ProductFormComponent },
];


