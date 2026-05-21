import { useState } from 'react'
import { api } from '../../api/client'
import styles from './CheckoutModal.module.css'

export default function CheckoutModal({ build, onClose, onSuccess }) {
  const [address, setAddress] = useState('')
  const [phone,   setPhone]   = useState('')
  const [error,   setError]   = useState('')
  const [loading, setLoading] = useState(false)
  const [orderId, setOrderId] = useState(null)

  const components = build?.components || []
  const total      = Number(build?.totalPrice || 0).toLocaleString('uk-UA')

  async function submit() {
    if (!address.trim() || !phone.trim()) { setError('Заповніть адресу та телефон'); return }
    setLoading(true)
    const r = await api.post('/api/orders', {
      buildId:         build.id,
      deliveryAddress: address.trim(),
      customerPhone:   phone.trim(),
    })
    setLoading(false)
    if (r.ok) {
      const order = await r.json()
      setOrderId(order.id)
      onSuccess?.()
    } else if (r.status === 401 || r.status === 403) {
      onClose()
    } else {
      setError(await r.text() || 'Помилка при оформленні')
    }
  }

  return (
    <div className="modal-overlay open" onClick={e => e.target === e.currentTarget && !orderId && onClose()}>
      <div className="modal" style={{maxWidth: 480}}>
        <button className="modal-close" onClick={onClose}>✕</button>

        {orderId ? (
          <div className={styles.success}>
            <div className={styles.successIcon}>✅</div>
            <div className={styles.successTitle}>Замовлення прийнято!</div>
            <div className={styles.successSub}>Ваш номер замовлення</div>
            <div className={styles.orderId}>#{orderId}</div>
            <p style={{fontSize:'13px',color:'var(--muted)'}}>Ми зв'яжемось з вами найближчим часом.</p>
            <button className="btn btn-secondary" style={{width:'100%',justifyContent:'center',marginTop:'16px'}}
              onClick={onClose}>Закрити</button>
          </div>
        ) : (
          <>
            <div className={styles.formTitle}>Оформлення замовлення</div>
            <p className={styles.formSub}>Перевірте збірку та вкажіть дані доставки</p>

            <div className={styles.summary}>
              {components.map(c => (
                <div key={c.id} className={styles.summaryRow}>
                  <div>
                    <div className={styles.sumCat}>{c.category}</div>
                    <div className={styles.sumName}>{c.name}</div>
                  </div>
                  <div className={styles.sumPrice}>{Number(c.price).toLocaleString('uk-UA')} ₴</div>
                </div>
              ))}
            </div>

            <div className={styles.totalLine}>
              <span>До сплати</span>
              <span className={styles.totalVal}>{total} ₴</span>
            </div>

            <div className="form-group">
              <label className="form-label">Адреса доставки</label>
              <input className="form-input" type="text" value={address}
                onChange={e => setAddress(e.target.value)}
                placeholder="м. Київ, вул. Хрещатик, 1, кв. 5" />
            </div>
            <div className="form-group">
              <label className="form-label">Номер телефону</label>
              <input className="form-input" type="tel" value={phone}
                onChange={e => setPhone(e.target.value)}
                placeholder="+380 50 123 45 67" />
            </div>

            {error && <div className="form-error show">{error}</div>}

            <button className="btn btn-primary"
              style={{width:'100%',justifyContent:'center',padding:'13px',fontSize:'14px'}}
              onClick={submit} disabled={loading}>
              {loading ? 'Оформлення...' : 'Підтвердити замовлення'}
            </button>
          </>
        )}
      </div>
    </div>
  )
}
