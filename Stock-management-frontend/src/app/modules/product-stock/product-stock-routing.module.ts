import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ProductStockListComponent } from './pages/product-stock-list/product-stock-list.component';
import { ProductStockFormComponent } from './pages/product-stock-form/product-stock-form.component';

const routes: Routes = [
  { path: '', component: ProductStockListComponent },
  { path: 'new', component: ProductStockFormComponent },
  { path: ':id/edit', component: ProductStockFormComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ProductStockRoutingModule { }
