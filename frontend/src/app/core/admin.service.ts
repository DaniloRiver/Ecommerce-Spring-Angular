import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import { Category, Product } from './models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/admin`;

  products() {
    return this.http.get<Product[]>(`${this.url}/products`);
  }

  /** id 0 (o ausente) crea; en otro caso actualiza. */
  saveProduct(data: FormData) {
    return this.http.post<Product>(`${this.url}/products`, data);
  }

  deleteProduct(id: number) {
    return this.http.delete(`${this.url}/products/${id}`);
  }

  saveCategory(name: string) {
    return this.http.post<Category>(`${this.url}/categories`, { name });
  }

  deleteCategory(id: number) {
    return this.http.delete(`${this.url}/categories/${id}`);
  }
}
