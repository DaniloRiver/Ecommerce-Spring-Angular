import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import { Order, OrderLine, OrderState } from './models';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/orders`;

  /** La API devuelve los propios a un USER y todos a un ADMIN. */
  list() {
    return this.http.get<Order[]>(this.url);
  }

  mine(userId: number) {
    return this.http.get<Order[]>(`${this.url}/by-user/${userId}`);
  }

  create(lines: OrderLine[]) {
    return this.http.post<Order>(this.url, {
      orderProducts: lines.map(({ productId, quantity }) => ({ productId, quantity })),
    });
  }

  updateState(id: number, state: OrderState) {
    const body = new FormData();
    body.set('id', String(id));
    body.set('state', state);
    return this.http.post(`${this.url}/update/state/order`, body, { responseType: 'text' });
  }
}
