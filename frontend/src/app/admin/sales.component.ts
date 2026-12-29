import { Component, inject } from '@angular/core';
import { AccountingService, Report } from '../core/accounting.service';
import { downloadCsv } from '../core/csv';
import { errorMessage } from '../core/error-message';

@Component({
  selector: 'app-admin-sales',
  standalone: false,
  template: `
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-3">
      <app-date-range (rangeChange)="load($event)" />
      <button type="button" class="btn btn-quiet" [disabled]="!report?.sales?.length" (click)="export()">Descargar CSV</button>
    </div>
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    @if (report) {
      <div class="figures">
        <div><span>Ventas</span><strong class="price">{{ report.sales.length }}</strong></div>
        <div><span>Total vendido</span><strong class="price">{{ report.salesTotal | currency:'USD' }}</strong></div>
      </div>
      <div class="panel table-responsive">
        <table class="table align-middle">
          <thead><tr><th>Pedido</th><th>Fecha</th><th>Cliente</th><th>Productos</th><th class="text-end">Total</th><th class="text-end">Ganancia</th></tr></thead>
          <tbody>
            @for (sale of report.sales; track sale.orderId) {
              <tr>
                <td>#{{ sale.orderId }}</td>
                <td class="text-nowrap">{{ sale.date | date:'dd/MM/yyyy HH:mm' }}</td>
                <td>{{ sale.customer }}</td>
                <td>
                  @for (line of sale.lines; track $index) {
                    <div>{{ line.quantity }} × {{ line.product }} <span class="text-secondary">({{ line.price | currency:'USD' }})</span></div>
                  }
                </td>
                <td class="text-end price">{{ sale.total | currency:'USD' }}</td>
                <td class="text-end">{{ sale.costComplete ? (sale.total - sale.cost | currency:'USD') : 'Sin costo' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="6">No hay ventas en estas fechas.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class AdminSalesComponent {
  private readonly accounting = inject(AccountingService);
  report?: Report;
  error = '';

  load({ from, to }: { from: string; to: string }): void {
    this.error = '';
    this.accounting.report(from, to).subscribe({
      next: report => this.report = report,
      error: e => { this.error = errorMessage(e); this.report = undefined; },
    });
  }

  export(): void {
    const rows: (string | number)[][] = [['Pedido', 'Fecha', 'Cliente', 'Producto', 'Cantidad', 'Precio', 'Importe']];
    for (const sale of this.report?.sales ?? []) {
      for (const line of sale.lines) {
        rows.push([sale.orderId, sale.date.slice(0, 10), sale.customer, line.product,
          line.quantity, line.price, Math.round(line.quantity * line.price * 100) / 100]);
      }
    }
    downloadCsv('ventas.csv', rows);
  }
}
