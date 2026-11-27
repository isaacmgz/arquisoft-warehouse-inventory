const cop = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
const num = new Intl.NumberFormat('es-CO');

export const formatCOP = (v) => cop.format(Number(v) || 0);
export const formatNumber = (v) => num.format(Number(v) || 0);

export function stockTone(qty) {
  const n = Number(qty) || 0;
  if (n === 0) return 'danger';
  if (n < 10) return 'warning';
  return 'success';
}
