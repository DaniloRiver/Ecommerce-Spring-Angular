import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './account/login.component';
import { OrdersComponent } from './account/orders.component';
import { RegisterComponent } from './account/register.component';
import { adminGuard, authGuard } from './core/guards';
import { PaymentResultComponent } from './payment/payment-result.component';
import { CartComponent } from './shop/cart.component';
import { CatalogComponent } from './shop/catalog.component';
import { CheckoutComponent } from './shop/checkout.component';
import { ProductDetailComponent } from './shop/product-detail.component';

const routes: Routes = [
  { path: '', component: CatalogComponent },
  { path: 'products/:id', component: ProductDetailComponent },
  { path: 'cart', component: CartComponent },
  { path: 'checkout', component: CheckoutComponent, canActivate: [authGuard] },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'orders', component: OrdersComponent, canActivate: [authGuard] },
  // Destinos a los que redirige la API al volver de PayPal
  { path: 'payment/:result', component: PaymentResultComponent },
  {
    path: 'admin',
    canMatch: [adminGuard],
    loadChildren: () => import('./admin/admin.module').then(m => m.AdminModule),
  },
  { path: '**', redirectTo: '' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
