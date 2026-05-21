import { useState } from 'react'
import { api } from '../../api/client'
import styles from './ComponentForm.module.css'

const CATEGORIES = ['CPU','MOTHERBOARD','GPU','RAM','PSU','SSD','COOLER','CASE','MONITOR']

export default function ComponentForm({ component, onSave, onClose }) {
  const isEdit = !!component?.id

  const [form, setForm] = useState({
    name:            component?.name            || '',
    category:        component?.category        || 'CPU',
    brand:           component?.brand           || '',
    price:           component?.price           || '',
    stockQuantity:   component?.stockQuantity   ?? 10,
    socketType:      component?.socketType      || '',
    ramType:         component?.ramType         || '',
    powerConsumptionW: component?.powerConsumptionW || '',
    powerCapacityW:  component?.powerCapacityW  || '',
    imageUrl:        component?.imageUrl        || '',
    description:     component?.description     || '',
  })
  const [error,   setError]   = useState('')
  const [loading, setLoading] = useState(false)

  const set = (key, val) => setForm(f => ({...f, [key]: val}))

  async function handleSubmit(e) {
    e.preventDefault()
    if (!form.name.trim() || !form.brand.trim()) { setError("Назва та бренд обов'язкові"); return }
    if (!form.price || Number(form.price) <= 0)   { setError('Вкажіть коректну ціну'); return }

    setLoading(true)
    const payload = {
      ...form,
      price:             Number(form.price),
      stockQuantity:     Number(form.stockQuantity)   || 0,
      powerConsumptionW: form.powerConsumptionW ? Number(form.powerConsumptionW) : null,
      powerCapacityW:    form.powerCapacityW    ? Number(form.powerCapacityW)    : null,
      socketType:        form.socketType || null,
      ramType:           form.ramType    || null,
    }

    const r = isEdit
      ? await api.put(`/api/admin/components/${component.id}`, payload)
      : await api.post('/api/admin/components', payload)

    setLoading(false)
    if (r.ok) {
      onSave(await r.json())
    } else {
      setError(await r.text() || 'Помилка збереження')
    }
  }

  return (
    <div className="modal-overlay open" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal" style={{maxWidth:560,maxHeight:'90vh',overflowY:'auto'}}>
        <button className="modal-close" onClick={onClose}>✕</button>
        <div style={{fontSize:18,fontWeight:700,marginBottom:20}}>
          {isEdit ? `Редагувати компонент #${component.id}` : 'Новий компонент'}
        </div>

        <form onSubmit={handleSubmit}>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Категорія *</label>
              <select className="form-input" value={form.category} onChange={e => set('category', e.target.value)}>
                {CATEGORIES.map(c => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Бренд *</label>
              <input className="form-input" value={form.brand}
                onChange={e => set('brand', e.target.value)} placeholder="Intel, AMD, ASUS..." />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Назва *</label>
            <input className="form-input" value={form.name}
              onChange={e => set('name', e.target.value)} placeholder="Intel Core i5-13400F" autoFocus />
          </div>

          <div className="form-group">
            <label className="form-label">Опис</label>
            <textarea className="form-input" rows={2} value={form.description}
              onChange={e => set('description', e.target.value)}
              placeholder="Короткий опис характеристик..." style={{resize:'vertical'}} />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Ціна (₴) *</label>
              <input className="form-input" type="number" min="0" value={form.price}
                onChange={e => set('price', e.target.value)} placeholder="8500" />
            </div>
            <div className="form-group">
              <label className="form-label">Залишок (шт.)</label>
              <input className="form-input" type="number" min="0" value={form.stockQuantity}
                onChange={e => set('stockQuantity', e.target.value)} />
            </div>
          </div>

          <div className={styles.optionalSection}>Додаткові параметри</div>
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Тип сокету</label>
              <input className="form-input" value={form.socketType}
                onChange={e => set('socketType', e.target.value)} placeholder="LGA1700, AM5..." />
            </div>
            <div className="form-group">
              <label className="form-label">Тип RAM</label>
              <input className="form-input" value={form.ramType}
                onChange={e => set('ramType', e.target.value)} placeholder="DDR4, DDR5" />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Споживання (Вт)</label>
              <input className="form-input" type="number" min="0" value={form.powerConsumptionW}
                onChange={e => set('powerConsumptionW', e.target.value)} placeholder="65" />
            </div>
            <div className="form-group">
              <label className="form-label">Потужність БЖ (Вт)</label>
              <input className="form-input" type="number" min="0" value={form.powerCapacityW}
                onChange={e => set('powerCapacityW', e.target.value)} placeholder="750" />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">URL зображення</label>
            <input className="form-input" value={form.imageUrl}
              onChange={e => set('imageUrl', e.target.value)}
              placeholder="https://..." />
          </div>

          {form.imageUrl && (
            <div className={styles.imgPreview}>
              <img src={form.imageUrl} alt="preview" onError={e => e.target.style.display='none'} />
            </div>
          )}

          {error && <div className="form-error show">{error}</div>}

          <div style={{display:'flex',gap:10,marginTop:4}}>
            <button type="submit" className="btn btn-primary" style={{flex:1,justifyContent:'center'}} disabled={loading}>
              {loading ? 'Збереження...' : isEdit ? 'Зберегти зміни' : 'Створити'}
            </button>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Скасувати</button>
          </div>
        </form>
      </div>
    </div>
  )
}
