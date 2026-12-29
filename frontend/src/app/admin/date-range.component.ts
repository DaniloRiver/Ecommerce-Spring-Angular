import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { localDate } from '../core/accounting.service';

@Component({
  selector: 'app-date-range',
  standalone: false,
  template: `
    <div class="d-flex flex-wrap gap-2 align-items-end">
      <label class="form-label mb-0">Desde
        <input #start type="date" class="form-control" [value]="from" (change)="set(start.value, to)">
      </label>
      <label class="form-label mb-0">Hasta
        <input #end type="date" class="form-control" [value]="to" (change)="set(from, end.value)">
      </label>
    </div>
  `,
})
export class DateRangeComponent implements OnInit {
  @Output() readonly rangeChange = new EventEmitter<{ from: string; to: string }>();

  from = `${new Date().getFullYear() - 1}-01-01`;
  to = localDate();

  ngOnInit(): void {
    this.rangeChange.emit({ from: this.from, to: this.to });
  }

  set(from: string, to: string): void {
    this.from = from;
    this.to = to;
    if (from && to) {
      this.rangeChange.emit({ from, to });
    }
  }
}
