import { Component, OnInit, inject } from '@angular/core';
import { CartService } from '../core/cart.service';
import { CatalogService } from '../core/catalog.service';
import { errorMessage } from '../core/error-message';
import { Category, Product } from '../core/models';

@Component({
  selector: 'app-catalog',
  standalone: false,
  template: `
    @if (featured; as product) {
      <section class="hero vichy">
        <div class="hero-copy stitched">
          <h1>Lo que el bebé usa todos los días</h1>
          <p>Ropa, alimentación y paseo en un solo lugar.</p>
          <a class="btn btn-buy btn-lg" routerLink="/" fragment="productos" (click)="scrollToProducts($event)">Ver productos</a>
        </div>
        <a class="hero-product" [routerLink]="['/products', product.id]">
          <img [src]="product.urlImage" [alt]="product.name">
          <span class="d-block h5 mb-0 mt-2">{{ product.name }}</span>
          <span class="price">{{ product.price | currency:'USD' }}</span>
        </a>
      </section>
    }
    <div id="productos" class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
      <h2 class="h3 mb-0">Productos</h2>
      <div class="chips" role="group" aria-label="Filtrar por categoría">
        <button type="button" class="btn btn-quiet btn-sm" [class.active]="!categoryId"
                [attr.aria-pressed]="!categoryId" (click)="categoryId = 0">Todo</button>
        @for (category of categories; track category.id) {
          <button type="button" class="btn btn-quiet btn-sm" [class.active]="categoryId === category.id"
                  [attr.aria-pressed]="categoryId === category.id" (click)="categoryId = category.id">{{ category.name }}</button>
        }
      </div>
    </div>
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    <div class="product-grid">
      @for (product of visible; track product.id) {
        <article class="product">
          <a class="product-frame" [routerLink]="['/products', product.id]" tabindex="-1" aria-hidden="true">
            <img class="product-img" [src]="product.urlImage" alt="" loading="lazy">
          </a>
          <h3><a [routerLink]="['/products', product.id]">{{ product.name }}</a></h3>
          <div class="product-foot">
            <span class="price">{{ product.price | currency:'USD' }}</span>
            <button type="button" class="btn btn-buy btn-sm" (click)="add(product)" [disabled]="product.stock === 0"
                    [attr.aria-label]="'Agregar ' + product.name + ' al carrito'">
              {{ product.stock === 0 ? 'Agotado' : addedId === product.id ? 'Agregado' : 'Agregar' }}
            </button>
          </div>
        </article>
      }
    </div>
    @if (!visible.length && !loading && !error) {
      <div class="empty vichy"><div class="stitched">No hay productos en esta categoría.</div></div>
    }
  `,
})
export class CatalogComponent implements OnInit {
  readonly cart = inject(CartService);
  private readonly catalog = inject(CatalogService);

  products: Product[] = [];
  categories: Category[] = [];
  categoryId = 0;
  loading = true;
  error = '';
  addedId = 0;

  /** Producto de portada: el primero que tenga foto propia. */
  get featured(): Product | undefined {
    return this.products.find(p => !p.urlImage.endsWith('/default.jpg'));
  }

  add(product: Product): void {
    this.cart.add(product);
    this.addedId = product.id;
    setTimeout(() => this.addedId = 0, 1500);
  }

  scrollToProducts(event: Event): void {
    event.preventDefault();
    document.getElementById('productos')?.scrollIntoView();
  }

  get visible(): Product[] {
    return this.categoryId ? this.products.filter(p => p.categoryId === this.categoryId) : this.products;
  }

  ngOnInit(): void {
    this.catalog.products().subscribe({
      next: products => { this.products = products; this.loading = false; },
      error: e => { this.error = errorMessage(e); this.loading = false; },
    });
    this.catalog.categories().subscribe({
      next: categories => this.categories = categories,
      error: e => this.error = errorMessage(e),
    });
  }
}
