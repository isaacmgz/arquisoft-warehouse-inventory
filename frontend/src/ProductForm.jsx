import { useEffect, useState } from 'react';
import { createProduct } from './api.js';

const EMPTY = { sku: '', name: '', description: '', category: '', unitPrice: '', initialStock: '' };

function validate(f) {
  const e = {};
  if (!f.warehouseId) e.warehouseId = 'Selecciona una sede.';
  if (!f.sku.trim()) e.sku = 'El SKU es obligatorio.';
  if (!f.name.trim()) e.name = 'El nombre es obligatorio.';
  if (!f.category.trim()) e.category = 'La categoría es obligatoria.';
  if (f.unitPrice === '' || Number.isNaN(Number(f.unitPrice))) e.unitPrice = 'Ingresa un precio válido.';
  else if (Number(f.unitPrice) < 0) e.unitPrice = 'El precio no puede ser negativo.';
  if (f.initialStock === '' || !Number.isInteger(Number(f.initialStock))) e.initialStock = 'Ingresa un número entero.';
  else if (Number(f.initialStock) < 0) e.initialStock = 'El stock no puede ser negativo.';
  return e;
}

export default function ProductForm({ warehouses, defaultWarehouseId, version, onClose, onCreated }) {
  const [form, setForm] = useState({ ...EMPTY, warehouseId: defaultWarehouseId ?? '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && !saving && onClose();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose, saving]);

  const set = (k) => (e) => {
    setForm((f) => ({ ...f, [k]: e.target.value }));
    setErrors((er) => ({ ...er, [k]: undefined }));
  };

  const submit = async (e) => {
    e.preventDefault();
    const v = validate(form);
    setErrors(v);
    setServerError(null);
    if (Object.keys(v).length) return;

    setSaving(true);
    try {
      const payload = {
        warehouseId: Number(form.warehouseId),
        sku: form.sku.trim(),
        name: form.name.trim(),
        description: form.description.trim(),
        category: form.category.trim(),
        unitPrice: Number(form.unitPrice),
        initialStock: Number(form.initialStock),
      };
      const created = await createProduct(payload, version);
      onCreated({ ...payload, ...(created || {}) });
    } catch (err) {
      setServerError(err);
      if (err.errors?.length) {
        const fe = {};
        err.errors.forEach(({ field, message }) => { if (field) fe[field] = message; });
        setErrors(fe);
      }
    } finally {
      setSaving(false);
    }
  };

  const field = (k, label, props = {}) => (
    <label className={`field ${errors[k] ? 'invalid' : ''}`}>
      <span>{label}</span>
      <input value={form[k]} onChange={set(k)} {...props} />
      {errors[k] && <small className="field-error">{errors[k]}</small>}
    </label>
  );

  return (
    <div className="overlay" onMouseDown={(e) => e.target === e.currentTarget && !saving && onClose()}>
      <form className="modal" onSubmit={submit} noValidate>
        <div className="modal-head">
          <h2>Registrar producto</h2>
          <button type="button" className="icon-btn" onClick={onClose} disabled={saving} aria-label="Cerrar">✕</button>
        </div>

        {serverError && (
          <div className="alert">
            <strong>{serverError.title}{serverError.status ? ` (${serverError.status})` : ''}</strong>
            <div>{serverError.detail}</div>
            {serverError.errors?.length > 0 && (
              <ul>
                {serverError.errors.map((e, i) => <li key={i}><b>{e.field}</b>: {e.message}</li>)}
              </ul>
            )}
          </div>
        )}

        <div className="form-grid">
          <label className={`field full ${errors.warehouseId ? 'invalid' : ''}`}>
            <span>Sede</span>
            <select value={form.warehouseId} onChange={set('warehouseId')}>
              <option value="">Selecciona…</option>
              {warehouses.map((w) => (
                <option key={w.id} value={w.id}>{w.code} · {w.name} ({w.city})</option>
              ))}
            </select>
            {errors.warehouseId && <small className="field-error">{errors.warehouseId}</small>}
          </label>
          {field('sku', 'SKU', { placeholder: 'Ej. LAP-001', autoFocus: true, maxLength: 40 })}
          {field('category', 'Categoría', { placeholder: 'Ej. Electrónica', maxLength: 60 })}
          <div className="full">{field('name', 'Nombre', { placeholder: 'Nombre del producto', maxLength: 120 })}</div>
          <label className={`field full ${errors.description ? 'invalid' : ''}`}>
            <span>Descripción <em className="muted">(opcional)</em></span>
            <textarea rows={2} maxLength={500} value={form.description} onChange={set('description')} />
            {errors.description && <small className="field-error">{errors.description}</small>}
          </label>
          {field('unitPrice', 'Precio unitario (COP)', { type: 'number', min: 0, step: 'any', inputMode: 'decimal' })}
          {field('initialStock', 'Stock inicial', { type: 'number', min: 0, step: 1, inputMode: 'numeric' })}
        </div>

        <div className="modal-actions">
          <button type="button" className="btn ghost" onClick={onClose} disabled={saving}>Cancelar</button>
          <button type="submit" className="btn primary" disabled={saving}>
            {saving ? 'Guardando…' : 'Registrar'}
          </button>
        </div>
      </form>
    </div>
  );
}
