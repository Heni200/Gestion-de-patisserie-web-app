import { Routes } from '@angular/router';
import { ErrorComponent } from '@modules/error/error.component';
import { Error404Component } from '@modules/error/pages/error404/error404.component';
import { Error500Component } from '@modules/error/pages/error500/error500.component';

export const routes: Routes = [
  {
    path: '',
    component: ErrorComponent,
    children: [
      { path: '', redirectTo: '404', pathMatch: 'full' },
      { path: '404', component: Error404Component },
      { path: '500', component: Error500Component },
      { path: '**', redirectTo: 'errors/404' },
    ],
  },
];
