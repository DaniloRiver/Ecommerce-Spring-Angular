import { Component, inject } from '@angular/core';
import { CartService } from '../core/cart.service';

@Component({
  selector: 'app-cart',
  standalone: false,
  template: `
    <h1 class="page-title">Carrito</h1>
    @if (cart.items().length) {
      <div class="split">
        <div class="sheet">
          @for (item of cart.items(); track item.productId) {
            <div class="line">
              <img class="thumb" [src]="item.urlImage" alt="">
              <div class="line-name">
                {{ item.name }}
                <div class="text-secondary fw-normal">{{ item.price | currency:'USD' }} c/u</div>
              </div>
              <div class="stepper">
                <button type="button" [attr.aria-label]="'Quitar una unidad de ' + item.name" [disabled]="item.quantity <= 1"
                        (click)="cart.setQuantity(item.productId, item.quantity - 1)">−</button>
                <input type="number" min="1" step="1" [attr.aria-label]="'Cantidad de ' + item.name"
                       [value]="item.quantity" (change)="update(item.productId, $event)">
                <button type="button" [attr.aria-label]="'Sumar una unidad de ' + item.name"
                        (click)="cart.setQuantity(item.productId, item.quantity + 1)">+</button>
              </div>
              <span class="price">{{ item.price * item.quantity | currency:'USD' }}</span>
              <button type="button" class="btn btn-sm btn-danger-quiet" (click)="cart.remove(item.productId)">Quitar</button>
            </div>
          }
        </div>
        <div class="summary stitched">
          <div class="total mb-3"><span>Total</span><span class="price">{{ cart.total() | currency:'USD' }}</span></div>
          <a class="btn btn-buy btn-lg w-100" routerLink="/checkout">Continuar al pago</a>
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
export class CartComponent {
  readonly cart = inject(CartService);

  update(productId: number, event: Event): void {
    const input = event.target as HTMLInputElement;
    this.cart.setQuantity(productId, input.valueAsNumber);
    input.value = String(this.cart.items().find(i => i.productId === productId)?.quantity ?? 1);
  }
}
