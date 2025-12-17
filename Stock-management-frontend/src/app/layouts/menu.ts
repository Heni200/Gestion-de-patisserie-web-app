import { MenuItem } from '@layouts/models/menu.model';

export class Menu {
  public static pages: MenuItem[] = [
    {
      group: 'Stock Management',
      separator: false,
      items: [
        {
          icon: 'assets/icons/heroicons/outline/chart-pie.svg',
          label: 'Dashboard',
          route: '/dashboard',
          children: [{ label: 'Overview', route: '/dashboard/overview' }],
        },
        {
          icon: 'assets/icons/heroicons/outline/cube.svg',
          label: 'Products',
          route: '/products',
          children: [
            { label: 'List', route: '/products/list' },
            { label: 'New', route: '/products/new' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/bookmark.svg',
          label: 'Categories',
          route: '/categories',
          children: [
            { label: 'List', route: '/categories/list' },
            { label: 'New', route: '/categories/new' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/folder.svg',
          label: 'Raw Materials',
          route: '/raw-materials',
          children: [
            { label: 'List', route: '/raw-materials/list' },
            { label: 'New', route: '/raw-materials/new' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/arrow-sm-right.svg',
          label: 'Production',
          route: '/production',
          children: [
            { label: 'List', route: '/production/list' },
            { label: 'New', route: '/production/new' },
          ],
        },
      ],
    },
    {
      group: 'Purchases',
      separator: false,
      items: [
        {
          icon: 'assets/icons/heroicons/outline/credit-card.svg',
          label: 'Purchases',
          route: '/purchases',
          children: [
            { label: 'List', route: '/purchases/list' },
            { label: 'New', route: '/purchases/new' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/users.svg',
          label: 'Suppliers',
          route: '/suppliers',
          children: [
            { label: 'List', route: '/suppliers/list' },
            { label: 'New', route: '/suppliers/new' },
          ],
        },
      ],
    },
    {
      group: 'Sales',
      separator: false,
      items: [
        {
          icon: 'assets/icons/heroicons/outline/currency-dollar.svg',
          label: 'Sales',
          route: '/sales',
          children: [
            { label: 'List', route: '/sales/list' },
            { label: 'New', route: '/sales/new' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/users.svg',
          label: 'Customers',
          route: '/customers',
          children: [
            { label: 'List', route: '/customers/list' },
            { label: 'New', route: '/customers/new' },
          ],
        },
      ],
    },
    {
      group: 'Stock',
      separator: false,
      items: [
        {
          icon: 'assets/icons/heroicons/outline/archive-box.svg',
          label: 'Product Stock',
          route: '/product-stock',
          children: [
            { label: 'List', route: '/product-stock/list' },
          ],
        },
        {
          icon: 'assets/icons/heroicons/outline/view-grid.svg',
          label: 'Raw Material Stock',
          route: '/raw-material-stock',
          children: [
            { label: 'List', route: '/raw-material-stock/list' },
          ],
        },
      ],
    },
    {
      group: 'Payments',
      separator: false,
      items: [
        {
          icon: 'assets/icons/heroicons/outline/users.svg',
          label: 'Customer Balances',
          route: '/payments/customer-balances',
        },
        {
          icon: 'assets/icons/heroicons/outline/users.svg',
          label: 'Supplier Balances',
          route: '/payments/supplier-balances',
        },
        {
          icon: 'assets/icons/heroicons/outline/credit-card.svg',
          label: 'Customer Payments',
          route: '/payments/customer-payments-history',
        },
        {
          icon: 'assets/icons/heroicons/outline/credit-card.svg',
          label: 'Supplier Payments',
          route: '/payments/supplier-payments-history',
        },
      ],
    },
  ];
}
