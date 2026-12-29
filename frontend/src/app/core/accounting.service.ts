import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';

export interface Sale {
  orderId: number;
  date: string;
  customer: string;
  lines: { product: string; quantity: number; price: number }[];
  total: number;
  cost: number;
  costComplete: boolean;
}

export interface AccountingEntry {
  id?: number;
  date: string;
  type: 'INCOME' | 'EXPENSE';
  concept: string;
  amount: number;
}

export interface Report {
  sales: Sale[];
  entries: AccountingEntry[];
  months: { month: string; income: number; cost: number; expenses: number; balance: number }[];
  salesTotal: number;
  otherIncome: number;
  costOfGoods: number;
  expenses: number;
  salesWithoutCost: number;
  balance: number;
}

/** Fecha local en formato yyyy-MM-dd (toISOString usaria UTC). */
export function localDate(date = new Date()): string {
  const two = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${two(date.getMonth() + 1)}-${two(date.getDate())}`;
}

@Injectable({ providedIn: 'root' })
export class AccountingService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/admin/accounting`;

  report(from: string, to: string) {
    return this.http.get<Report>(`${this.url}/report`, { params: { from, to } });
  }

  addEntry(entry: AccountingEntry) {
    return this.http.post<AccountingEntry>(`${this.url}/entries`, entry);
  }

  deleteEntry(id: number) {
    return this.http.delete(`${this.url}/entries/${id}`);
  }
}
