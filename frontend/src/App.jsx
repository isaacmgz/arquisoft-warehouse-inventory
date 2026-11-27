import { useCallback, useEffect, useRef, useState } from 'react';
import { DEFAULT_VERSION, getWarehouses, productsPath, request } from './api.js';
import { formatCOP, formatNumber, stockTone } from './format.js';
import ProductForm from './ProductForm.jsx';

const WAKE_DELAY_MS = 3000;

/** Devuelve true si la petición lleva más de WAKE_DELAY_MS cargando. */
function useSlow(loading) {
  const [slow, setSlow] = useState(false);
  useEffect(() => {
    if (!loading) { setSlow(false); return; }
    const t = setTimeout(() => setSlow(true), WAKE_DELAY_MS);
    return () => clearTimeout(t);
  }, [loading]);
  return slow;
}

export default function App() {
  const [version, setVersion] = useState(DEFAULT_VERSION === '1' ? '1' : '2');

  const [warehouses, setWarehouses] = useState([]);
  const [whLoading, setWhLoading] = useState(true);
  const [whError, setWhError] = useState(null);
  const [selectedId, setSelectedId] = useState(null);

  const [productsUrl, setProductsUrl] = useState(null);
  const [data, setData] = useState(null);
  const [pLoading, setPLoading] = useState(false);
  const [pError, setPError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  const [showForm, setShowForm] = useState(false);
  const [toast, setToast] = useState(null);
  const toastTimer = useRef();

  const whSlow = useSlow(whLoading);
  const pSlow = useSlow(pLoading);

  // Sedes
  const loadWarehouses = useCallback(() => {
    const ctrl = new AbortController();
    setWhLoading(true);
    setWhError(null);
    getWarehouses(version, ctrl.signal)
      .then((res) => {
        const list = res?._embedded?.warehouses ?? [];
        setWarehouses(list);
        setSelectedId((cur) => (cur && list.some((w) => w.id === cur) ? cur : list[0]?.id ?? null));
      })
      .catch((e) => { if (e.name !== 'AbortError') setWhError(e); })
      .finally(() => { if (!ctrl.signal.aborted) setWhLoading(false); });
    return ctrl;
  }, [version]);

  useEffect(() => {
    const ctrl = loadWarehouses();
    return () => ctrl.abort();
  }, [loadWarehouses]);

  // Al cambiar de sede se vuelve a la primera página.
  useEffect(() => {
    setProductsUrl(selectedId ? productsPath(selectedId) : null);
  }, [selectedId]);

  // Productos (se recarga también al cambiar la versión).
  useEffect(() => {
    if (!productsUrl) { setData(null); return; }
    const ctrl = new AbortController();
    setPLoading(true);
    setPError(null);
    request(productsUrl, { version, signal: ctrl.signal })
      .then(setData)
      .catch((e) => { if (e.name !== 'AbortError') setPError(e); })
      .finally(() => { if (!ctrl.signal.aborted) setPLoading(false); });
    return () => ctrl.abort();
  }, [productsUrl, version, reloadKey]);

  const showToast = (msg) => {
    clearTimeout(toastTimer.current);
    setToast(msg);
    toastTimer.current = setTimeout(() => setToast(null), 4000);
  };

  const onCreated = (product) => {
    setShowForm(false);
    showToast(`Producto "${product?.name ?? ''}" registrado correctamente.`);
    if (product?.warehouseId && String(product.warehouseId) !== String(selectedId)) {
      setSelectedId(product.warehouseId);
    } else if (selectedId) {
      setProductsUrl(productsPath(selectedId));
      setReloadKey((k) => k + 1);
    }
  };

  const products = data?._embedded?.products ?? [];
  const page = data?.page;
  const links = data?._links ?? {};
  const summary = data?.summary;
  const selected = warehouses.find((w) => w.id === selectedId);

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="logo" aria-hidden>📦</span>
          <div>
            <h1>Warehouse Inventory <span className="muted">· Equipo 3</span></h1>
            <p className="subtitle">Arquitectura de Software · Universidad de Antioquia</p>
          </div>
        </div>
        <div className="version" role="group" aria-label="Versión de la API">
          <span className="version-label">X-API-Version</span>
          <div className="segmented">
            {['1', '2'].map((v) => (
              <button key={v} type="button" className={version === v ? 'active' : ''} onClick={() => setVersion(v)} aria-pressed={version === v}>
                v{v}
              </button>
            ))}
          </div>
        </div>
      </header>

      <main className="content">
        {/* Sedes */}
        <section className="panel">
          <div className="panel-head">
            <h2>Sedes</h2>
            <button type="button" className="btn primary" onClick={() => setShowForm(true)} disabled={!warehouses.length}>
              + Registrar producto
            </button>
          </div>

          {whLoading && <Loading slow={whSlow} label="Cargando sedes…" />}
          {!whLoading && whError && <ErrorBox error={whError} onRetry={loadWarehouses} />}
          {!whLoading && !whError && !warehouses.length && <Empty text="No hay sedes registradas." />}
          {!whLoading && !whError && warehouses.length > 0 && (
            <div className="wh-grid">
              {warehouses.map((w) => (
                <button key={w.id} type="button" className={`wh-card ${w.id === selectedId ? 'selected' : ''}`} onClick={() => setSelectedId(w.id)}>
                  <span className="wh-code">{w.code}</span>
                  <span className="wh-name">{w.name}</span>
                  <span className="wh-city">📍 {w.city}</span>
                </button>
              ))}
            </div>
          )}
        </section>

        {/* Resumen v2 */}
        {version === '2' && selected && (
          <section className="summary">
            <Stat label="Total de productos" value={summary ? formatNumber(summary.totalProducts) : '—'} icon="🏷️" />
            <Stat label="Total de unidades" value={summary ? formatNumber(summary.totalUnits) : '—'} icon="📦" />
            <Stat label="Valor del inventario" value={summary ? formatCOP(summary.totalInventoryValue) : '—'} icon="💰" accent />
          </section>
        )}
        {version === '1' && selected && (
          <div className="hint">El resumen del inventario solo está disponible en la <b>v2</b> de la API.</div>
        )}

        {/* Inventario */}
        {selected && (
          <section className="panel">
            <div className="panel-head">
              <div>
                <h2>Inventario · {selected.name}</h2>
                <p className="muted small">{selected.code} · {selected.city}{selected.address ? ` · ${selected.address}` : ''}</p>
              </div>
            </div>

            {pLoading && !data && <Loading slow={pSlow} label="Cargando productos…" />}
            {!pLoading && pError && <ErrorBox error={pError} onRetry={() => setReloadKey((k) => k + 1)} />}
            {!pError && data && products.length === 0 && <Empty text="Esta sede aún no tiene productos registrados." />}
            {!pError && products.length > 0 && (
              <div className={`table-wrap ${pLoading ? 'dim' : ''}`}>
                <table>
                  <thead>
                    <tr>
                      <th>SKU</th>
                      <th>Nombre</th>
                      <th className="hide-sm">Categoría</th>
                      <th className="num">Precio</th>
                      <th className="num">Stock</th>
                    </tr>
                  </thead>
                  <tbody>
                    {products.map((p) => (
                      <tr key={p.id}>
                        <td><code>{p.sku}</code></td>
                        <td>
                          <div className="p-name">{p.name}</div>
                          {p.description && <div className="p-desc">{p.description}</div>}
                        </td>
                        <td className="hide-sm"><span className="chip">{p.category}</span></td>
                        <td className="num">{formatCOP(p.unitPrice)}</td>
                        <td className="num"><span className={`badge ${stockTone(p.stockQuantity)}`}>{formatNumber(p.stockQuantity)}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            {!pError && page && page.totalElements > 0 && (
              <div className="pager">
                <span className="muted">
                  Página {page.number + 1} de {Math.max(page.totalPages, 1)} · {formatNumber(page.totalElements)} productos
                </span>
                <div className="pager-btns">
                  <button type="button" className="btn ghost" disabled={!links.first || pLoading || page.number === 0} onClick={() => setProductsUrl(links.first.href)}>«</button>
                  <button type="button" className="btn ghost" disabled={!links.prev || pLoading} onClick={() => setProductsUrl(links.prev.href)}>‹ Anterior</button>
                  <button type="button" className="btn ghost" disabled={!links.next || pLoading} onClick={() => setProductsUrl(links.next.href)}>Siguiente ›</button>
                  <button type="button" className="btn ghost" disabled={!links.last || pLoading || page.number >= page.totalPages - 1} onClick={() => setProductsUrl(links.last.href)}>»</button>
                </div>
              </div>
            )}
          </section>
        )}
      </main>

      <footer className="footer muted small">API: <code>{import.meta.env.VITE_API_URL || 'https://inventory-api-ycnx.onrender.com'}</code> · Header <code>X-API-Version: {version}</code></footer>

      {showForm && (
        <ProductForm
          warehouses={warehouses}
          defaultWarehouseId={selectedId}
          version={version}
          onClose={() => setShowForm(false)}
          onCreated={onCreated}
        />
      )}

      {toast && <div className="toast" role="status">✅ {toast}</div>}
    </div>
  );
}

function Stat({ label, value, icon, accent }) {
  return (
    <div className={`stat ${accent ? 'accent' : ''}`}>
      <span className="stat-icon" aria-hidden>{icon}</span>
      <div>
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
      </div>
    </div>
  );
}

function Loading({ label, slow }) {
  return (
    <div className="state">
      <span className="spinner" aria-hidden />
      <div>
        <div>{label}</div>
        {slow && (
          <div className="muted small">
            ☕ Despertando el servidor… El plan gratuito de Render puede tardar hasta ~50 s en la primera petición.
          </div>
        )}
      </div>
    </div>
  );
}

function ErrorBox({ error, onRetry }) {
  return (
    <div className="state error">
      <div>
        <strong>{error.title || 'Error'}{error.status ? ` (${error.status})` : ''}</strong>
        <div className="small">{error.detail || error.message}</div>
      </div>
      {onRetry && <button type="button" className="btn ghost" onClick={onRetry}>Reintentar</button>}
    </div>
  );
}

function Empty({ text }) {
  return <div className="state empty">🗂️ {text}</div>;
}
