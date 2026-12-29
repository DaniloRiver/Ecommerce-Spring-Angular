import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import { Category, Product } from './models';

/** Catalogo publico. */
@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/home`;

  products() {
    return this.http.get<Product[]>(this.url);
  }

  product(id: number) {
    return this.http.get<Product>(`${this.url}/${id}`);
  }

  categories() {
    return this.http.get<Category[]>(`${this.url}/categories`);
  }
}
