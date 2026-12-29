import { Component, ElementRef, OnInit, ViewChild, inject } from '@angular/core';
import { FormBuilder, FormControl, Validators } from '@angular/forms';
import { AdminService } from '../core/admin.service';
import { CatalogService } from '../core/catalog.service';
import { errorMessage } from '../core/error-message';
import { Category, Product } from '../core/models';

@Component({
  selector: 'app-admin-products',
  standalone: false,
  template: `
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    <div class="row g-4">
      <div class="col-lg-4"><form class="panel" [formGroup]="form" (ngSubmit)="save()">
        <h2 class="h5">{{ form.value.id ? 'Editar producto' : 'Nuevo producto' }}</h2>
        <label class="form-label" for="name">Nombre</label>
        <input id="name" class="form-control mb-2" formControlName="name">
        <label class="form-label" for="code">Código</label>
        <input id="code" class="form-control mb-2" formControlName="code">
        <label class="form-label" for="description">Descripción</label>
        <textarea id="description" class="form-control mb-2" rows="3" formControlName="description"></textarea>
        <label class="form-label" for="price">Precio</label>
        <input id="price" type="number" min="0.01" step="0.01" class="form-control mb-2" formControlName="price">
        <label class="form-label" for="cost">Costo de compra (opcional)</label>
        <input id="cost" type="number" min="0" step="0.01" class="form-control mb-2" formControlName="cost">
        <label class="form-label" for="stock">Existencias (vacío = sin control)</label>
        <input id="stock" type="number" min="0" step="1" class="form-control mb-2" formControlName="stock">
        <label class="form-label" for="category">Categoría</label>
        <select id="category" class="form-select mb-2" formControlName="categoryId">
          <option [ngValue]="0" disabled>Seleccione…</option>
          @for (category of categories; track category.id) {
            <option [ngValue]="category.id">{{ category.name }}</option>
          }
        </select>
        <label class="form-label" for="image">Imagen (JPG, PNG, GIF o WEBP, máx. 5 MB)</label>
        <input #fileInput id="image" type="file" accept="image/jpeg,image/png,image/gif,image/webp"
               class="form-control mb-3" (change)="selectImage($event)">
        <button class="btn btn-primary" [disabled]="form.invalid || sending">Guardar</button>
        @if (form.value.id) { <button type="button" class="btn btn-link" (click)="reset()">Cancelar</button> }
      </form></div>
      <div class="col-lg-8">
        <p>Inventario al costo: <span class="price">{{ inventoryValue | currency:'USD' }}</span></p>
        <div class="panel table-responsive">
        <table class="table align-middle">
          <thead><tr><th></th><th>Nombre</th><th>Precio</th><th>Costo</th><th>Existencias</th><th></th></tr></thead>
          <tbody>
            @for (product of products; track product.id) {
              <tr>
                <td><img class="thumb" [src]="product.urlImage" alt=""></td>
                <td>{{ product.name }}<div class="text-secondary">{{ product.code }}</div></td>
                <td>{{ product.price | currency:'USD' }}</td>
                <td>{{ product.cost != null ? (product.cost | currency:'USD') : 'Sin dato' }}</td>
                <td>
                  @if (product.stock == null) { Sin control }
                  @else if (product.stock === 0) { <span class="status status-CANCELLED">Agotado</span> }
                  @else if (product.stock <= 5) { <span class="status status-PENDING">Quedan {{ product.stock }}</span> }
                  @else { {{ product.stock }} }
                </td>
                <td class="text-end text-nowrap">
                  <button type="button" class="btn btn-sm btn-quiet me-1" (click)="edit(product)">Editar</button>
                  <!-- Segundo clic para confirmar -->
                  <button type="button" class="btn btn-sm btn-danger-quiet" (click)="remove(product.id)">
                    {{ confirmId === product.id ? '¿Confirmar?' : 'Borrar' }}
                  </button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div></div>
    </div>
  `,
})
export class AdminProductsComponent implements OnInit {
  private readonly admin = inject(AdminService);
  private readonly catalog = inject(CatalogService);
  @ViewChild('fileInput') private fileInput?: ElementRef<HTMLInputElement>;

  readonly form = inject(FormBuilder).nonNullable.group({
    id: [0],
    name: ['', Validators.required],
    code: ['', Validators.required],
    description: ['', Validators.required],
    price: [0, [Validators.required, Validators.min(0.01)]],
    categoryId: [0, Validators.min(1)],
    cost: new FormControl<number | null>(null, Validators.min(0)),
    stock: new FormControl<number | null>(null, [Validators.min(0), Validators.pattern(/^\d+$/)]),
  });
  products: Product[] = [];
  categories: Category[] = [];
  image?: File;
  confirmId = 0;
  sending = false;
  error = '';

  get inventoryValue(): number {
    return this.products.reduce((sum, p) => sum + (p.cost ?? 0) * (p.stock ?? 0), 0);
  }

  ngOnInit(): void {
    this.load();
    this.catalog.categories().subscribe({
      next: categories => this.categories = categories,
      error: e => this.error = errorMessage(e),
    });
  }

  selectImage(event: Event): void {
    this.image = (event.target as HTMLInputElement).files?.[0];
  }

  edit(product: Product): void {
    this.reset();
    const { id, name, code, description, price, categoryId, cost = null, stock = null } = product;
    this.form.setValue({ id, name, code, description, price, categoryId, cost, stock });
  }

  reset(): void {
    this.form.reset();
    this.image = undefined;
    if (this.fileInput) {
      this.fileInput.nativeElement.value = '';
    }
  }

  save(): void {
    const data = new FormData();
    // Un costo o unas existencias vacios no se envian
    Object.entries(this.form.getRawValue())
      .filter(([, value]) => value !== null)
      .forEach(([key, value]) => data.set(key, String(value)));
    if (this.image) {
      data.set('image', this.image);
    }
    this.sending = true;
    this.error = '';
    this.admin.saveProduct(data).subscribe({
      next: () => { this.sending = false; this.reset(); this.load(); },
      error: e => { this.error = errorMessage(e); this.sending = false; },
    });
  }

  remove(id: number): void {
    if (this.confirmId !== id) {
      this.confirmId = id;
      return;
    }
    this.confirmId = 0;
    this.error = '';
    this.admin.deleteProduct(id).subscribe({
      next: () => this.load(),
      error: e => this.error = errorMessage(e),
    });
  }

  private load(): void {
    this.admin.products().subscribe({
      next: products => this.products = products,
      error: e => this.error = errorMessage(e),
    });
  }
}
