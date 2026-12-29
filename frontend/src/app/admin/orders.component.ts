import { Component, OnInit, inject } from '@angular/core';
import { errorMessage } from '../core/error-message';
import { ORDER_STATE_LABELS, Order, OrderState } from '../core/models';
import { OrderService } from '../core/order.service';

@Component({
  selector: 'app-admin-orders',
  standalone: false,
  template: `
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    <div class="panel table-responsive">
      <table class="table align-middle">
        <thead><tr><th>Pedido</th><th>Fecha</th><th>Usuario</th><th>Total</th><th>Estado</th></tr></thead>
        <tbody>
          @for (order of orders; track order.id) {
            <tr>
              <td>#{{ order.id }}</td>
              <td>{{ order.dateCreated | date:'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ order.userId }}</td>
              <td>{{ order.totalOrderPrice | currency:'USD' }}</td>
              <td>
                <select class="form-select w-auto" [attr.aria-label]="'Estado del pedido ' + order.id"
                        (change)="change(order, $event)">
                  @for (state of states; track state) {
                    <option [value]="state" [selected]="state === order.orderState">{{ labels[state] }}</option>
                  }
                </select>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class AdminOrdersComponent implements OnInit {
  private readonly orderService = inject(OrderService);

  readonly labels = ORDER_STATE_LABELS;
  readonly states: OrderState[] = ['PENDING', 'CONFIRMED', 'CANCELLED'];
  orders: Order[] = [];
  error = '';

  ngOnInit(): void {
    this.orderService.list().subscribe({
      next: orders => this.orders = [...orders].sort((a, b) => b.id - a.id),
      error: e => this.error = errorMessage(e),
    });
  }

  change(order: Order, event: Event): void {
    const select = event.target as HTMLSelectElement;
    const state = select.value as OrderState;
    this.error = '';
    this.orderService.updateState(order.id, state).subscribe({
      next: () => order.orderState = state,
      error: e => { this.error = errorMessage(e); select.value = order.orderState; },
    });
  }
}
