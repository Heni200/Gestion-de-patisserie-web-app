import { Routes } from '@angular/router';

export const PAYMENTS_ROUTES: Routes = [
  {
    path: 'customer-balances',
    loadComponent: () =>
      import('./pages/customer-balances/customer-balances.component').then(
        (m) => m.CustomerBalancesComponent
      ),
  },
  {
    path: 'supplier-balances',
    loadComponent: () =>
      import('./pages/supplier-balances/supplier-balances.component').then(
        (m) => m.SupplierBalancesComponent
      ),
  },
  {
    path: 'customer-payment-form',
    loadComponent: () =>
      import('./pages/customer-payment-form/customer-payment-form.component').then(
        (m) => m.CustomerPaymentFormComponent
      ),
  },
  {
    path: 'supplier-payment-form',
    loadComponent: () =>
      import('./pages/supplier-payment-form/supplier-payment-form.component').then(
        (m) => m.SupplierPaymentFormComponent
      ),
  },
  {
    path: 'customer-payments-history',
    loadComponent: () =>
      import('./pages/customer-payments-history/customer-payments-history.component').then(
        (m) => m.CustomerPaymentsHistoryComponent
      ),
  },
  {
    path: 'supplier-payments-history',
    loadComponent: () =>
      import('./pages/supplier-payments-history/supplier-payments-history.component').then(
        (m) => m.SupplierPaymentsHistoryComponent
      ),
  },
];

