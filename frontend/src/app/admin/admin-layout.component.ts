import { Component } from '@angular/core';

@Component({
  selector: 'app-admin-layout',
  standalone: false,
  template: `
    <h1 class="page-title">Administración</h1>
    <nav class="admin-tabs" aria-label="Administración">
      <a class="btn btn-quiet" routerLink="products" routerLinkActive="active">Productos</a>
      <a class="btn btn-quiet" routerLink="categories" routerLinkActive="active">Categorías</a>
      <a class="btn btn-quiet" routerLink="orders" routerLinkActive="active">Pedidos</a>
      <a class="btn btn-quiet" routerLink="sales" routerLinkActive="active">Ventas</a>
      <a class="btn btn-quiet" routerLink="accounting" routerLinkActive="active">Contabilidad</a>
    </nav>
    <router-outlet />
  `,
})
export class AdminLayoutComponent {}
