import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BrowserModule } from '@angular/platform-browser';

import { LoginComponent } from './account/login.component';
import { OrdersComponent } from './account/orders.component';
import { RegisterComponent } from './account/register.component';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { authInterceptor } from './core/auth.interceptor';
import { PaymentResultComponent } from './payment/payment-result.component';
import { CartComponent } from './shop/cart.component';
import { CatalogComponent } from './shop/catalog.component';
import { CheckoutComponent } from './shop/checkout.component';
import { ProductDetailComponent } from './shop/product-detail.component';

@NgModule({
  declarations: [
    AppComponent,
    CatalogComponent,
    ProductDetailComponent,
    CartComponent,
    CheckoutComponent,
    LoginComponent,
    RegisterComponent,
    OrdersComponent,
    PaymentResultComponent,
  ],
  imports: [BrowserModule, FormsModule, ReactiveFormsModule, AppRoutingModule],
  providers: [provideHttpClient(withInterceptors([authInterceptor]))],
  bootstrap: [AppComponent],
})
export class AppModule {}
