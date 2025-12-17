import { Routes } from '@angular/router';
import { ProductStockListComponent } from './pages/product-stock-list/product-stock-list.component';

export const routes: Routes = [
  { path: 'list', component: ProductStockListComponent },
  { path: '', redirectTo: 'list', pathMatch: 'full' },
];
