import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getJson, api } from '../api/client'
import Header from '../components/Header'
import styles from './ProfilePage.module.css'

const STATUS_LABEL = {
  PENDING:   'В обробці',
  CONFIRMED: 'Підтверджено',
  SHIPPED:   'Відправлено',
  DELIVERED: 'Доставлено',
  CANCELLED: 'Скасовано',
}

export default function ProfilePage() {
  const { user } = useAuth()
  const [orders,   setOrders]   = useState([])
  const [loading,  setLoading]  = useState(true)
  const [selected, setSelected] = useState(null)

  useEffect(() => {
    getJson('/api/orders/my')
      .then(setOrders)
      .catch(() => setOrders([]))
      .finally(() => setLoading(false))
  }, [])

  async function cancelOrder(id) {
    if (!confirm(`Скасувати замовлення #${id}?`)) return
    const r = await api.patch(`/api/orders/${id}/cancel`)
    if (r.ok) {
      const updated = await r.json()
      setOrders(prev => prev.map(o => o.id === id ? updated : o))
    } else {
      alert(await r.text())
    }
  }

  const totalSpent   = orders.reduce((s, o) => s + Number(o.totalAmount), 0)
  const activeStatus = orders.find(o => o.status !== 'CANCELLED')?.status || null

  const initials = user
    ? (user.firstName[0] + (user.lastName?.[0] || '')).toUpperCase()
    : '?'

  const regDate = user?.createdAt
    ? new Date(user.createdAt).toLocaleDateString('uk-UA', { day:'numeric', month:'long', year:'numeric' })
    : null

  return (
    <>
      <Header onOpenAuth={() => {}} />
      <div className={styles.page}>

        {/* USER CARD */}
        <div className="panel">
          <div className="panel-head">Особистий кабінет</div>
          <div className={styles.userCard}>
            {user?.photoUrl
              ? <img src={user.photoUrl} alt="" className={styles.avatarBig} referrerPolicy="no-referrer" />
              : <div className={styles.avatarBig} style={{background:'linear-gradient(135deg,var(--accent),#a855f7)',color:'#fff',fontSize:28,fontWeight:700,display:'flex',alignItems:'center',justifyContent:'center'}}>{initials}</div>
            }
            <div className={styles.userDetails}>
              <div className={styles.fullname}>{user?.firstName} {user?.lastName}</div>
              <div className={styles.email}>{user?.email}</div>
              <div className={styles.meta}>
                {regDate && <div className={styles.chip}>📅 Зареєстровано: <strong>{regDate}</strong></div>}
                <div className={`${styles.chip} ${styles.roleChip}`}>{user?.role === 'ADMIN' ? '🛡 Адміністратор' : '👤 Користувач'}</div>
              </div>
            </div>
          </div>

          <div className={styles.statsRow}>
            <div className={styles.stat}>
              <div className={styles.statVal}>{orders.length}</div>
              <div className={styles.statLabel}>Замовлень</div>
            </div>
            <div className={styles.stat}>
              <div className={styles.statVal}>{totalSpent.toLocaleString('uk-UA')} ₴</div>
              <div className={styles.statLabel}>Витрачено</div>
            </div>
            <div className={styles.stat}>
              <div className={styles.statVal}>{activeStatus ? STATUS_LABEL[activeStatus] : '—'}</div>
              <div className={styles.statLabel}>Активний статус</div>
            </div>
          </div>
        </div>

        {/* ORDERS */}
        <div className="panel">
          <div className="panel-head">Мої замовлення</div>
          {loading ? (
            <div className="loader">
              <div className="dot"/><div className="dot"/><div className="dot"/>
            </div>
          ) : orders.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon">🛒</div>
              <div className="empty-text">Замовлень ще немає.<br/>Зберіть свій ПК та оформте перше замовлення!</div>
            </div>
          ) : (
            <div className={styles.tableWrap}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>#</th><th>Дата</th><th>Сума</th><th>Статус</th><th>Дії</th>
                  </tr>
                </thead>
                <tbody>
                  {orders.map(o => (
                    <tr key={o.id}>
                      <td><strong>#{o.id}</strong></td>
                      <td>{o.orderDate ? new Date(o.orderDate).toLocaleDateString('uk-UA') : '—'}</td>
                      <td className={styles.priceCell}>{Number(o.totalAmount).toLocaleString('uk-UA')} ₴</td>
                      <td><span className={`status-badge status-${o.status}`}>{STATUS_LABEL[o.status] || o.status}</span></td>
                      <td>
                        <div style={{display:'flex',gap:6,flexWrap:'wrap'}}>
                          <button className="btn btn-sm btn-secondary" onClick={() => setSelected(o)}>Деталі</button>
                          {o.status === 'PENDING' && (
                            <button className="btn btn-sm btn-danger" onClick={() => cancelOrder(o.id)}>Скасувати</button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div style={{textAlign:'center'}}>
          <Link to="/" className="btn btn-secondary">← Повернутись до конфігуратора</Link>
        </div>
      </div>

      {selected && <OrderDetailModal order={selected} onClose={() => setSelected(null)} />}
    </>
  )
}

function OrderDetailModal({ order, onClose }) {
  return (
    <div className="modal-overlay open" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal" style={{maxWidth:520,maxHeight:'80vh',overflowY:'auto'}}>
        <button className="modal-close" onClick={onClose}>✕</button>
        <div style={{fontSize:18,fontWeight:700,marginBottom:16}}>Замовлення #{order.id}</div>

        <div style={{background:'var(--surface2)',border:'1px solid var(--border)',borderRadius:10,padding:'12px 16px',marginBottom:16,fontSize:13,display:'grid',gridTemplateColumns:'1fr 1fr',gap:8}}>
          {[
            ['Дата', order.orderDate ? new Date(order.orderDate).toLocaleString('uk-UA') : '—'],
            ['Статус', <span className={`status-badge status-${order.status}`}>{STATUS_LABEL[order.status]}</span>],
            ['Адреса', order.deliveryAddress || '—'],
            ['Телефон', order.customerPhone || '—'],
          ].map(([label, val], i) => (
            <div key={i}>
              <div style={{fontSize:10,fontWeight:700,textTransform:'uppercase',letterSpacing:'.4px',color:'var(--muted)',marginBottom:2}}>{label}</div>
              <div>{val}</div>
            </div>
          ))}
        </div>

        {order.components?.map(c => (
          <div key={c.id} style={{display:'flex',justifyContent:'space-between',alignItems:'center',padding:'10px 0',borderBottom:'1px solid var(--border)',fontSize:13}}>
            <div>
              <div style={{fontSize:10,fontWeight:700,textTransform:'uppercase',color:'var(--muted)',marginBottom:2}}>{c.category}</div>
              <div style={{fontWeight:500}}>{c.name}</div>
            </div>
            <div style={{fontWeight:700,color:'var(--green)',whiteSpace:'nowrap',marginLeft:12}}>{Number(c.price).toLocaleString('uk-UA')} ₴</div>
          </div>
        ))}

        <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',padding:'14px 0 4px',borderTop:'2px solid var(--border)',marginTop:4}}>
          <span style={{fontSize:13,fontWeight:600,color:'var(--muted)'}}>Разом</span>
          <span style={{fontSize:22,fontWeight:700,color:'var(--green)'}}>{Number(order.totalAmount).toLocaleString('uk-UA')} ₴</span>
        </div>
      </div>
    </div>
  )
}
