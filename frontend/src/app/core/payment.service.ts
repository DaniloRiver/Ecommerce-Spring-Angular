import { DOCUMENT } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, tap } from 'rxjs';
import { environment } from '../../environments/environment';

/** Pedido que se esta pagando desde el carrito actual. */
export const CHECKOUT_ORDER_KEY = 'checkoutOrder';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly http = inject(HttpClient);
  private readonly document = inject(DOCUMENT);

  /** Pide el pago a la API y envia el navegador a PayPal. */
  pay(orderId: number) {
    return this.http.post<{ url: string }>(`${environment.apiUrl}/payment`, { orderId }).pipe(
      tap(({ url }) => this.document.location.assign(url)),
      map(() => undefined),
    );
  }
}
