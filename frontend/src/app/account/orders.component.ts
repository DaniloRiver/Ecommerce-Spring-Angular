import { Component, OnInit, inject } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { CatalogService } from '../core/catalog.service';
import { errorMessage } from '../core/error-message';
import { ORDER_STATE_LABELS, Order } from '../core/models';
import { OrderService } from '../core/order.service';
import { PaymentService } from '../core/payment.service';

@Component({
  selector: 'app-orders',
  standalone: false,
  template: `
    <h1 class="page-title">Mis pedidos</h1>
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    @for (order of orders; track order.id) {
      <article class="sheet mb-3">
        <div class="line justify-content-between">
          <div>
            <h2 class="h5 mb-0">Pedido {{ order.id }}</h2>
            <span class="text-secondary">{{ order.dateCreated | date:'dd/MM/yyyy HH:mm' }}</span>
          </div>
          <span class="status status-{{ order.orderState }}">{{ labels[order.orderState] }}</span>
        </div>
        @for (line of order.orderProducts; track $index) {
          <div class="line">
            <span class="line-name">{{ line.quantity }} × {{ names.get(line.productId) ?? 'Producto ' + line.productId }}</span>
            <span class="text-secondary">{{ line.price | currency:'USD' }} c/u</span>
          </div>
        }
        <div class="line justify-content-between">
          <span>Total <span class="price fs-4 ms-2">{{ order.totalOrderPrice | currency:'USD' }}</span></span>
          @if (order.orderState === 'PENDING') {
            <button type="button" class="btn btn-buy" [disabled]="paying" (click)="pay(order.id)">Pagar con PayPal</button>
          }
        </div>
      </article>
    } @empty {
      @if (!loading && !error) {
        <div class="empty vichy"><div class="stitched">
          <p class="h5">Todavía no tienes pedidos</p>
          <a class="btn btn-buy" routerLink="/">Ver productos</a>
        </div></div>
      }
    }
  `,
})
export class OrdersComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly orderService = inject(OrderService);
  private readonly catalog = inject(CatalogService);
  private readonly payments = inject(PaymentService);

  readonly labels = ORDER_STATE_LABELS;
  orders: Order[] = [];
  names = new Map<number, string>();
  loading = true;
  paying = false;
  error = '';

  ngOnInit(): void {
    this.orderService.mine(this.auth.userId()).subscribe({
      next: orders => { this.orders = [...orders].sort((a, b) => b.id - a.id); this.loading = false; },
      error: e => { this.error = errorMessage(e); this.loading = false; },
    });
    this.catalog.products().subscribe(products => this.names = new Map(products.map(p => [p.id, p.name])));
  }

  pay(orderId: number): void {
    this.paying = true;
    this.error = '';
    this.payments.pay(orderId).subscribe({
      error: e => { this.error = errorMessage(e); this.paying = false; },
    });
  }
}
