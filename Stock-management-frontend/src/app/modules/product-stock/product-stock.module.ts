import { NgModule } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { ProductStockRoutingModule } from './product-stock-routing.module';
import { ProductStockListComponent } from './pages/product-stock-list/product-stock-list.component';
import { SharedModule } from '../../shared/shared.module';

@NgModule({
  declarations: [
    ProductStockListComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    ProductStockRoutingModule,
    SharedModule
  ],
  providers: [
    DatePipe
  ]
})
export class ProductStockModule { }
