import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';

import { AdminAccountingComponent } from './accounting.component';
import { AdminLayoutComponent } from './admin-layout.component';
import { DateRangeComponent } from './date-range.component';
import { AdminSalesComponent } from './sales.component';
import { AdminCategoriesComponent } from './categories.component';
import { AdminOrdersComponent } from './orders.component';
import { AdminProductsComponent } from './products.component';

const routes: Routes = [
  {
    path: '',
    component: AdminLayoutComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'products' },
      { path: 'products', component: AdminProductsComponent },
      { path: 'categories', component: AdminCategoriesComponent },
      { path: 'orders', component: AdminOrdersComponent },
      { path: 'sales', component: AdminSalesComponent },
      { path: 'accounting', component: AdminAccountingComponent },
    ],
  },
];

@NgModule({
  declarations: [AdminLayoutComponent, AdminProductsComponent, AdminCategoriesComponent, AdminOrdersComponent, AdminSalesComponent, AdminAccountingComponent, DateRangeComponent],
  imports: [CommonModule, ReactiveFormsModule, RouterModule.forChild(routes)],
})
export class AdminModule {}
