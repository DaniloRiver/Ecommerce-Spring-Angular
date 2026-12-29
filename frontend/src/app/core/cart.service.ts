import { Injectable, computed, signal } from '@angular/core';
import { Product } from './models';

export interface CartItem {
  productId: number;
  name: string;
  price: number;
  urlImage: string;
  quantity: number;
}

const KEY = 'cart';

@Injectable({ providedIn: 'root' })
export class CartService {
  readonly items = signal<CartItem[]>(readCart());
  readonly count = computed(() => this.items().reduce((sum, item) => sum + item.quantity, 0));
  /** Total orientativo: el precio que se cobra lo calcula la API. */
  readonly total = computed(() => this.items().reduce((sum, item) => sum + item.price * item.quantity, 0));

  add(product: Product): void {
    const existing = this.items().find(item => item.productId === product.id);
    if (existing) {
      this.setQuantity(product.id, existing.quantity + 1);
      return;
    }
    const { id, name, price, urlImage } = product;
    this.save([...this.items(), { productId: id, name, price, urlImage, quantity: 1 }]);
  }

  setQuantity(productId: number, quantity: number): void {
    const value = Math.max(1, Math.floor(quantity) || 1);
    this.save(this.items().map(item => item.productId === productId ? { ...item, quantity: value } : item));
  }

  remove(productId: number): void {
    this.save(this.items().filter(item => item.productId !== productId));
  }

  clear(): void {
    this.save([]);
  }

  private save(items: CartItem[]): void {
    localStorage.setItem(KEY, JSON.stringify(items));
    this.items.set(items);
  }
}

function readCart(): CartItem[] {
  try {
    const items = JSON.parse(localStorage.getItem(KEY) ?? '[]');
    return Array.isArray(items) ? items : [];
  } catch {
    return [];
  }
}
