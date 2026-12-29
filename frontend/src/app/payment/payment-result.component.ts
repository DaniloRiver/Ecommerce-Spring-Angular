import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CartService } from '../core/cart.service';
import { CHECKOUT_ORDER_KEY } from '../core/payment.service';

@Component({
  selector: 'app-payment-result',
  standalone: false,
  template: `
    <div class="empty vichy"><div class="stitched">
      @switch (result) {
        @case ('success') {
          <h1 class="h3">Pago recibido</h1>
          <p>Tu pedido quedó confirmado.</p>
        }
        @case ('cancel') {
          <h1 class="h3">Pago cancelado</h1>
          <p>El pedido sigue pendiente y puedes pagarlo cuando quieras.</p>
        }
        @default {
          <h1 class="h3">No se completó el pago</h1>
          <p>Revisa el pedido e intenta pagarlo de nuevo.</p>
        }
      }
      <a class="btn btn-buy" routerLink="/orders">Ver mis pedidos</a>
    </div></div>
  `,
})
export class PaymentResultComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly cart = inject(CartService);
  result = '';

  ngOnInit(): void {
    this.result = this.route.snapshot.paramMap.get('result') ?? '';
    const orderId = this.route.snapshot.queryParamMap.get('orderId');
    // Solo se vacia el carrito si lo pagado es el pedido creado desde el
    if (this.result === 'success' && orderId && orderId === localStorage.getItem(CHECKOUT_ORDER_KEY)) {
      this.cart.clear();
      localStorage.removeItem(CHECKOUT_ORDER_KEY);
    }
  }
}
