import { Routes } from '@angular/router';
import { CategoriesListComponent } from '@modules/categories/pages/categories-list/categories-list.component';
import { CategoryFormComponent } from '@modules/categories/pages/category-form/category-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: CategoriesListComponent },
  { path: 'new', component: CategoryFormComponent },
  { path: ':id/edit', component: CategoryFormComponent },
];


