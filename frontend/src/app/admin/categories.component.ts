import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AdminService } from '../core/admin.service';
import { CatalogService } from '../core/catalog.service';
import { errorMessage } from '../core/error-message';
import { Category } from '../core/models';

@Component({
  selector: 'app-admin-categories',
  standalone: false,
  template: `
    <div class="form-narrow panel">
      @if (error) { <div class="alert alert-danger">{{ error }}</div> }
      <form class="d-flex gap-2 mb-3" [formGroup]="form" (ngSubmit)="save()">
        <input class="form-control" formControlName="name" placeholder="Nueva categoría" aria-label="Nueva categoría">
        <button class="btn btn-primary" [disabled]="form.invalid">Agregar</button>
      </form>
      <ul class="list-group list-group-flush">
        @for (category of categories; track category.id) {
          <li class="list-group-item d-flex justify-content-between align-items-center">
            {{ category.name }}
            <button type="button" class="btn btn-sm btn-danger-quiet" (click)="remove(category.id)">
              {{ confirmId === category.id ? '¿Confirmar?' : 'Borrar' }}
            </button>
          </li>
        }
      </ul>
    </div>
  `,
})
export class AdminCategoriesComponent implements OnInit {
  private readonly admin = inject(AdminService);
  private readonly catalog = inject(CatalogService);

  readonly form = inject(FormBuilder).nonNullable.group({ name: ['', Validators.required] });
  categories: Category[] = [];
  confirmId = 0;
  error = '';

  ngOnInit(): void {
    this.load();
  }

  save(): void {
    this.error = '';
    this.admin.saveCategory(this.form.getRawValue().name).subscribe({
      next: () => { this.form.reset(); this.load(); },
      error: e => this.error = errorMessage(e),
    });
  }

  remove(id: number): void {
    if (this.confirmId !== id) {
      this.confirmId = id;
      return;
    }
    this.confirmId = 0;
    this.error = '';
    this.admin.deleteCategory(id).subscribe({
      next: () => this.load(),
      error: e => this.error = errorMessage(e),
    });
  }

  private load(): void {
    this.catalog.categories().subscribe({
      next: categories => this.categories = categories,
      error: e => this.error = errorMessage(e),
    });
  }
}
