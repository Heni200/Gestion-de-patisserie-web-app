import { Routes } from '@angular/router';
import { RawMaterialsListComponent } from '@modules/raw-materials/pages/raw-materials-list/raw-materials-list.component';
import { RawMaterialFormComponent } from '@modules/raw-materials/pages/raw-material-form/raw-material-form.component';

export const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'list', component: RawMaterialsListComponent },
  { path: 'new', component: RawMaterialFormComponent },
  { path: ':id/edit', component: RawMaterialFormComponent },
];


