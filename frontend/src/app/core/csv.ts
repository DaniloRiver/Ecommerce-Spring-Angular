/** CSV para Excel. Los textos que empiezan como formula se neutralizan (los escribe el usuario). */
export function toCsv(rows: (string | number)[][]): string {
  return rows.map(row => row.map(cell).join(',')).join('\r\n');
}

function cell(value: string | number): string {
  if (typeof value === 'number') {
    return String(value);
  }
  const safe = /^[=+\-@\t\r]/.test(value) ? `'${value}` : value;
  return `"${safe.replace(/"/g, '""')}"`;
}

export function downloadCsv(name: string, rows: (string | number)[][]): void {
  // El BOM hace que Excel lea los acentos
  const url = URL.createObjectURL(new Blob(['\ufeff' + toCsv(rows)], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a');
  link.href = url;
  link.download = name;
  link.click();
  URL.revokeObjectURL(url);
}
