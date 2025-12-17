import { Routes } from '@angular/router';
import { ProductionListComponent } from '@modules/production/pages/production-list/production-list.component';
import { ProductionFormComponent } from '@modules/production/pages/production-form/production-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: ProductionListComponent },
  { path: 'new', component: ProductionFormComponent },
  { path: ':id/edit', component: ProductionFormComponent },
];


