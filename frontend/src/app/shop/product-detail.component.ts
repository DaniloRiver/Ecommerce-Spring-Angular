import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CartService } from '../core/cart.service';
import { CatalogService } from '../core/catalog.service';
import { errorMessage } from '../core/error-message';
import { Product } from '../core/models';

@Component({
  selector: 'app-product-detail',
  standalone: false,
  template: `
    <a class="btn btn-quiet btn-sm mb-4" routerLink="/">Volver al catálogo</a>
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    @if (product) {
      <div class="detail">
        <div class="product-frame"><img class="product-img" [src]="product.urlImage" [alt]="product.name"></div>
        <div>
          <h1 class="page-title mb-2">{{ product.name }}</h1>
          <p class="price mb-3">{{ product.price | currency:'USD' }}</p>
          <p class="fs-5">{{ product.description }}</p>
          <p class="text-secondary">Código {{ product.code }}</p>
          <div class="d-flex flex-wrap gap-2 mt-4">
            <button type="button" class="btn btn-buy btn-lg" [disabled]="product.stock === 0" (click)="cart.add(product)">
              {{ product.stock === 0 ? 'Agotado' : 'Agregar al carrito' }}
            </button>
            <a class="btn btn-quiet btn-lg" routerLink="/cart">Ver carrito ({{ cart.count() }})</a>
          </div>
        </div>
      </div>
    }
  `,
})
export class ProductDetailComponent implements OnInit {
  readonly cart = inject(CartService);
  private readonly catalog = inject(CatalogService);
  private readonly route = inject(ActivatedRoute);

  product?: Product;
  error = '';

  ngOnInit(): void {
    this.catalog.product(Number(this.route.snapshot.paramMap.get('id'))).subscribe({
      next: product => this.product = product,
      error: e => this.error = errorMessage(e),
    });
  }
}
