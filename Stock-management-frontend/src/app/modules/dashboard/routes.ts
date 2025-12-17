import { Routes } from '@angular/router';
import { StockDashboardComponent } from '@modules/dashboard/pages/stock-dashboard/stock-dashboard.component';
import { DashboardComponent } from '@modules/dashboard/dashboard.component';

export const routes: Routes = [
  {
    path: '',
    component: DashboardComponent,
    children: [
      { path: '', redirectTo: 'overview', pathMatch: 'full' },
      { path: 'overview', component: StockDashboardComponent },
      { path: '**', redirectTo: 'overview' },
    ],
  },
];
