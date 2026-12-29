import { toCsv } from './csv';

describe('toCsv', () => {
  it('escapa comillas y deja los numeros como numeros', () => {
    expect(toCsv([['a "b"', 5]])).toBe('"a ""b""",5');
  });

  it('neutraliza textos que Excel ejecutaria como formula', () => {
    expect(toCsv([['=1+1', '@x']])).toBe('"\'=1+1","\'@x"');
  });
});
