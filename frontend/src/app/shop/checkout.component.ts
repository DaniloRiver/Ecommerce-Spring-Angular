import { Component, inject } from '@angular/core';
import { of, switchMap, tap } from 'rxjs';
import { CartService } from '../core/cart.service';
import { errorMessage } from '../core/error-message';
import { OrderService } from '../core/order.service';
import { CHECKOUT_ORDER_KEY, PaymentService } from '../core/payment.service';

@Component({
  selector: 'app-checkout',
  standalone: false,
  template: `
    <h1 class="page-title">Revisa tu pedido</h1>
    @if (cart.items().length) {
      <div class="split">
        <div class="sheet">
          @for (item of cart.items(); track item.productId) {
            <div class="line">
              <img class="thumb" [src]="item.urlImage" alt="">
              <span class="line-name">{{ item.quantity }} × {{ item.name }}</span>
              <span class="price">{{ item.price * item.quantity | currency:'USD' }}</span>
            </div>
          }
        </div>
        <div class="summary stitched">
          <div class="total mb-3"><span>Total</span><span class="price">{{ cart.total() | currency:'USD' }}</span></div>
          @if (error) {
            <div class="alert alert-danger">
              {{ error }}
              @if (orderId) { <div>El pedido quedó pendiente en <a routerLink="/orders">Mis pedidos</a>.</div> }
            </div>
          }
          <button type="button" class="btn btn-buy btn-lg w-100" [disabled]="sending" (click)="pay()">
            {{ sending ? 'Redirigiendo…' : 'Pagar con PayPal' }}
          </button>
          <a class="btn btn-link w-100 mt-2" routerLink="/cart">Editar carrito</a>
        </div>
      </div>
    } @else {
      <div class="empty vichy"><div class="stitched">
        <p class="h5">El carrito está vacío</p>
        <a class="btn btn-buy" routerLink="/">Ver productos</a>
      </div></div>
    }
  `,
})
export class CheckoutComponent {
  readonly cart = inject(CartService);
  private readonly orders = inject(OrderService);
  private readonly payments = inject(PaymentService);

  orderId = 0;
  sending = false;
  error = '';

  pay(): void {
    this.sending = true;
    this.error = '';
    // Al reintentar se reutiliza el pedido ya creado en lugar de duplicarlo
    const order$ = this.orderId
      ? of({ id: this.orderId })
      : this.orders.create(this.cart.items()).pipe(tap(order => {
          this.orderId = order.id;
          localStorage.setItem(CHECKOUT_ORDER_KEY, String(order.id));
        }));
    order$.pipe(switchMap(order => this.payments.pay(order.id))).subscribe({
      error: e => { this.error = errorMessage(e); this.sending = false; },
    });
  }
}
