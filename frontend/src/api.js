// Cliente HTTP mínimo para la API de inventario (HAL+JSON / problem+json).

export const API_URL = (import.meta.env.VITE_API_URL || 'https://inventory-api-ycnx.onrender.com').replace(/\/+$/, '');
export const DEFAULT_VERSION = String(import.meta.env.VITE_API_VERSION || '2');

export class ApiError extends Error {
  constructor(status, problem) {
    super(problem?.detail || problem?.title || `Error HTTP ${status}`);
    this.status = status;
    this.title = problem?.title || 'Error';
    this.detail = problem?.detail || this.message;
    this.errors = Array.isArray(problem?.errors) ? problem.errors : [];
  }
}

/**
 * Convierte un href HATEOAS en una URL utilizable. Se respeta la ruta y la query
 * que entrega el servidor; solo se fuerza el origen configurado por si el proxy
 * de Render devuelve http:// en lugar de https://.
 */
export function resolveHref(href) {
  try {
    const u = new URL(href, API_URL);
    const base = new URL(API_URL);
    if (u.host === base.host) u.protocol = base.protocol;
    return u.toString();
  } catch {
    return href;
  }
}

export async function request(pathOrUrl, { version, method = 'GET', body, signal } = {}) {
  const url = /^https?:\/\//.test(pathOrUrl) ? resolveHref(pathOrUrl) : `${API_URL}${pathOrUrl}`;
  const headers = {
    Accept: 'application/hal+json, application/json, application/problem+json',
    'X-API-Version': String(version || DEFAULT_VERSION),
  };
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let res;
  try {
    res = await fetch(url, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined, signal });
  } catch (e) {
    if (e.name === 'AbortError') throw e;
    throw new ApiError(0, { title: 'Sin conexión', detail: 'No fue posible contactar la API. Verifica tu conexión o intenta de nuevo.' });
  }

  const text = await res.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = { detail: text }; }
  }
  if (!res.ok) throw new ApiError(res.status, data);
  return data;
}

export const getWarehouses = (version, signal) => request('/api/warehouses?size=50', { version, signal });

export const productsPath = (warehouseId) =>
  `/api/products?warehouseId=${encodeURIComponent(warehouseId)}&page=0&size=10&sort=name,asc`;

export const createProduct = (payload, version) => request('/api/products', { method: 'POST', body: payload, version });
