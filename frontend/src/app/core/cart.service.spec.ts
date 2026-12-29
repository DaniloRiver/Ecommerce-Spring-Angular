import { TestBed } from '@angular/core/testing';
import { CartService } from './cart.service';
import { Product } from './models';

const product: Product = { id: 1, name: 'P', code: 'C', description: 'D', urlImage: 'x', price: 10, categoryId: 1 };

describe('CartService', () => {
  let cart: CartService;

  beforeEach(() => {
    localStorage.clear();
    cart = TestBed.inject(CartService);
  });

  it('acumula cantidades y calcula el total', () => {
    cart.add(product);
    cart.add(product);
    expect(cart.items().length).toBe(1);
    expect(cart.count()).toBe(2);
    expect(cart.total()).toBe(20);
  });

  it('no admite cantidades menores que 1 ni decimales', () => {
    cart.add(product);
    cart.setQuantity(1, -3);
    expect(cart.count()).toBe(1);
    cart.setQuantity(1, 2.7);
    expect(cart.count()).toBe(2);
  });

  it('guarda en localStorage y permite quitar', () => {
    cart.add(product);
    expect(JSON.parse(localStorage.getItem('cart')!).length).toBe(1);
    cart.remove(1);
    expect(cart.items()).toEqual([]);
  });
});
