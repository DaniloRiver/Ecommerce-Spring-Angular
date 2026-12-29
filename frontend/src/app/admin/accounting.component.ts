import { Component, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AccountingEntry, AccountingService, Report, localDate } from '../core/accounting.service';
import { errorMessage } from '../core/error-message';

@Component({
  selector: 'app-admin-accounting',
  standalone: false,
  template: `
    <app-date-range class="d-block mb-3" (rangeChange)="load($event)" />
    @if (error) { <div class="alert alert-danger">{{ error }}</div> }
    @if (report) {
      <div class="figures">
        <div><span>Ventas</span><strong class="price">{{ report.salesTotal | currency:'USD' }}</strong></div>
        <div><span>Otros ingresos</span><strong class="price">{{ report.otherIncome | currency:'USD' }}</strong></div>
        <div><span>Costo de lo vendido</span><strong class="price">{{ report.costOfGoods | currency:'USD' }}</strong></div>
        <div><span>Gastos</span><strong class="price">{{ report.expenses | currency:'USD' }}</strong></div>
        <div><span>Ganancia</span><strong class="price" [class.negative]="report.balance < 0">{{ report.balance | currency:'USD' }}</strong></div>
      </div>
    }
    @if (report?.salesWithoutCost) {
      <div class="alert alert-warning">
        {{ report!.salesWithoutCost }} venta(s) incluyen productos sin costo registrado, así que la ganancia está sobrestimada.
      </div>
    }
    <div class="split split-wide">
      <div>
        @if (report) {
          <div class="panel table-responsive mb-3">
            <h2 class="h5">Por mes</h2>
            <table class="table">
              <thead><tr><th>Mes</th><th class="text-end">Ingresos</th><th class="text-end">Costo</th><th class="text-end">Gastos</th><th class="text-end">Ganancia</th></tr></thead>
              <tbody>
                @for (month of report.months; track month.month) {
                  <tr>
                    <td>{{ month.month + '-01' | date:'MM/yyyy' }}</td>
                    <td class="text-end">{{ month.income | currency:'USD' }}</td>
                    <td class="text-end">{{ month.cost | currency:'USD' }}</td>
                    <td class="text-end">{{ month.expenses | currency:'USD' }}</td>
                    <td class="text-end price">{{ month.balance | currency:'USD' }}</td>
                  </tr>
                } @empty {
                  <tr><td colspan="5">No hay movimientos en estas fechas.</td></tr>
                }
              </tbody>
            </table>
          </div>
          <div class="panel table-responsive">
            <h2 class="h5">Movimientos registrados</h2>
            <table class="table align-middle">
              <tbody>
                @for (entry of report.entries; track entry.id) {
                  <tr>
                    <td>{{ entry.date | date:'dd/MM/yyyy' }}</td>
                    <td>{{ entry.concept }}<div class="text-secondary">{{ entry.type === 'EXPENSE' ? 'Gasto' : 'Ingreso' }}</div></td>
                    <td class="text-end price">{{ entry.amount | currency:'USD' }}</td>
                    <td class="text-end">
                      <button type="button" class="btn btn-sm btn-danger-quiet" (click)="remove(entry.id!)">
                        {{ confirmId === entry.id ? '¿Confirmar?' : 'Borrar' }}
                      </button>
                    </td>
                  </tr>
                } @empty {
                  <tr><td>Aquí aparecen los gastos e ingresos que registres.</td></tr>
                }
              </tbody>
            </table>
          </div>
        }
      </div>
      <form class="panel" [formGroup]="form" (ngSubmit)="save()">
        <h2 class="h5">Registrar movimiento</h2>
        <label class="form-label" for="type">Tipo</label>
        <select id="type" class="form-select mb-2" formControlName="type">
          <option value="EXPENSE">Gasto</option>
          <option value="INCOME">Ingreso fuera de la tienda</option>
        </select>
        <label class="form-label" for="date">Fecha</label>
        <input id="date" type="date" class="form-control mb-2" formControlName="date">
        <label class="form-label" for="concept">Concepto</label>
        <input id="concept" class="form-control mb-2" maxlength="200" formControlName="concept">
        <label class="form-label" for="amount">Importe</label>
        <input id="amount" type="number" min="0.01" step="0.01" class="form-control mb-3" formControlName="amount">
        <p class="text-secondary">La compra de mercancía no se registra aquí: se descuenta como costo al venderla.</p>
        <button class="btn btn-primary w-100" [disabled]="form.invalid || sending">Registrar</button>
      </form>
    </div>
  `,
})
export class AdminAccountingComponent {
  private readonly accounting = inject(AccountingService);

  readonly form = inject(FormBuilder).nonNullable.group({
    type: ['EXPENSE' as AccountingEntry['type']],
    date: [localDate(), Validators.required],
    concept: ['', Validators.required],
    amount: [0, [Validators.required, Validators.min(0.01)]],
  });
  report?: Report;
  confirmId = 0;
  sending = false;
  error = '';
  private range = { from: '', to: '' };

  load(range = this.range): void {
    this.range = range;
    this.error = '';
    this.accounting.report(range.from, range.to).subscribe({
      next: report => this.report = report,
      error: e => { this.error = errorMessage(e); this.report = undefined; },
    });
  }

  save(): void {
    this.sending = true;
    this.error = '';
    this.accounting.addEntry(this.form.getRawValue()).subscribe({
      next: () => { this.sending = false; this.form.reset(); this.load(); },
      error: e => { this.error = errorMessage(e); this.sending = false; },
    });
  }

  remove(id: number): void {
    if (this.confirmId !== id) {
      this.confirmId = id;
      return;
    }
    this.confirmId = 0;
    this.accounting.deleteEntry(id).subscribe({
      next: () => this.load(),
      error: e => this.error = errorMessage(e),
    });
  }
}
