import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { getJson, api } from '../api/client'
import { useToast } from '../context/ToastContext'
import Header from '../components/Header'
import ComponentForm from '../components/admin/ComponentForm'
import styles from './AdminPage.module.css'

const STATUS_LABEL = {
  PENDING:'В обробці', CONFIRMED:'Підтверджено',
  SHIPPED:'Відправлено', DELIVERED:'Доставлено', CANCELLED:'Скасовано'
}
const ALL_STATUSES = ['PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED']

export default function AdminPage() {
  const [tab,        setTab]        = useState('dashboard')
  const [stats,      setStats]      = useState(null)
  const [components, setComponents] = useState([])
  const [orders,     setOrders]     = useState([])
  const [users,      setUsers]      = useState([])
  const [loading,    setLoading]    = useState(false)
  const [formTarget, setFormTarget] = useState(null) // null = closed, {} = new, comp = edit

  const showToast = useToast()

  useEffect(() => {
    loadTab(tab)
  }, [tab])

  async function loadTab(t) {
    setLoading(true)
    try {
      if (t === 'dashboard') setStats(await getJson('/api/admin/stats'))
      if (t === 'components') setComponents(await getJson('/api/admin/components'))
      if (t === 'orders') setOrders(await getJson('/api/admin/orders'))
      if (t === 'users') setUsers(await getJson('/api/admin/users'))
    } catch (e) {
      showToast('Помилка завантаження: ' + e.message, false)
    }
    setLoading(false)
  }

  async function deleteComponent(id) {
    if (!confirm('Видалити компонент?')) return
    const r = await api.delete(`/api/admin/components/${id}`)
    if (r.ok) {
      setComponents(prev => prev.filter(c => c.id !== id))
      showToast('Компонент видалено', true)
    } else {
      showToast('Помилка видалення', false)
    }
  }

  async function updateOrderStatus(id, status) {
    const r = await api.patch(`/api/admin/orders/${id}/status`, { status })
    if (r.ok) {
      const updated = await r.json()
      setOrders(prev => prev.map(o => o.id === id ? updated : o))
      showToast('Статус оновлено', true)
    } else {
      showToast('Помилка оновлення', false)
    }
  }

  async function deleteOrder(id) {
    const r = await api.delete(`/api/admin/orders/${id}`)
    if (r.ok) {
      setOrders(prev => prev.filter(o => o.id !== id))
      showToast('Замовлення видалено', true)
    } else {
      showToast(await r.text() || 'Помилка видалення', false)
    }
  }

  async function deleteCancelledOrders() {
    const cancelled = orders.filter(o => o.status === 'CANCELLED')
    if (!confirm(`Видалити ${cancelled.length} скасованих замовлень?`)) return
    for (const o of cancelled) await deleteOrder(o.id)
  }

  function onSaveComponent(saved) {
    setComponents(prev => {
      const idx = prev.findIndex(c => c.id === saved.id)
      return idx >= 0 ? prev.map(c => c.id === saved.id ? saved : c) : [saved, ...prev]
    })
    setFormTarget(null)
    showToast('Збережено', true)
  }

  return (
    <>
      <Header onOpenAuth={() => {}} />
      <div className={styles.page}>
        <aside className="panel">
          <div className="panel-head">Адміністрування</div>
          {[
            { key: 'dashboard',  label: '📊 Дашборд' },
            { key: 'components', label: '🔧 Компоненти' },
            { key: 'orders',     label: '📦 Замовлення' },
            { key: 'users',      label: '👥 Користувачі' },
          ].map(item => (
            <div key={item.key}
              className={`${styles.navItem} ${tab === item.key ? styles.navActive : ''}`}
              onClick={() => setTab(item.key)}>
              {item.label}
            </div>
          ))}
          <div style={{padding:'12px 18px',borderTop:'1px solid var(--border)'}}>
            <Link to="/" className="btn btn-ghost btn-sm" style={{width:'100%',justifyContent:'center'}}>← На головну</Link>
          </div>
        </aside>

        <main>
          {loading && (
            <div className="loader">
              <div className="dot"/><div className="dot"/><div className="dot"/>
            </div>
          )}

          {!loading && tab === 'dashboard' && stats && <Dashboard stats={stats} />}

          {!loading && tab === 'components' && (
            <ComponentsTab
              components={components}
              onAdd={() => setFormTarget({})}
              onEdit={c => setFormTarget(c)}
              onDelete={deleteComponent}
            />
          )}

          {!loading && tab === 'orders' && (
            <OrdersTab orders={orders} onStatusChange={updateOrderStatus}
              onDelete={id => { if (confirm('Видалити замовлення?')) deleteOrder(id) }}
              onDeleteAll={deleteCancelledOrders} />
          )}

          {!loading && tab === 'users' && <UsersTab users={users} />}
        </main>
      </div>

      {formTarget !== null && (
        <ComponentForm
          component={formTarget.id ? formTarget : null}
          onSave={onSaveComponent}
          onClose={() => setFormTarget(null)}
        />
      )}
    </>
  )
}

/* ── ДАШБОРД ── */
function Dashboard({ stats }) {
  return (
    <div className={styles.statsGrid}>
      {[
        { label: 'Компонентів', val: stats.components, icon: '🔧' },
        { label: 'Користувачів', val: stats.users,     icon: '👥' },
        { label: 'Замовлень',   val: stats.orders,     icon: '📦' },
        { label: 'Дохід (без скасованих)', val: Number(stats.revenue).toLocaleString('uk-UA') + ' ₴', icon: '💰' },
      ].map(s => (
        <div key={s.label} className="panel" style={{padding:24}}>
          <div style={{fontSize:32,marginBottom:8}}>{s.icon}</div>
          <div style={{fontSize:28,fontWeight:700,color:'var(--accent)'}}>{s.val}</div>
          <div style={{fontSize:13,color:'var(--muted)',marginTop:4}}>{s.label}</div>
        </div>
      ))}
    </div>
  )
}

/* ── КОМПОНЕНТИ ── */
function ComponentsTab({ components, onAdd, onEdit, onDelete }) {
  const [search, setSearch] = useState('')
  const filtered = components.filter(c =>
    c.name.toLowerCase().includes(search.toLowerCase()) ||
    c.category.toLowerCase().includes(search.toLowerCase())
  )

  return (
    <div className="panel">
      <div className={styles.tabHeader}>
        <div style={{fontWeight:700,fontSize:16}}>Компоненти ({components.length})</div>
        <div style={{display:'flex',gap:10}}>
          <input className="form-input" style={{width:240}} placeholder="Пошук..." value={search}
            onChange={e => setSearch(e.target.value)} />
          <button className="btn btn-primary btn-sm" onClick={onAdd}>+ Додати</button>
        </div>
      </div>
      <div className={styles.tableWrap}>
        <table className={styles.table}>
          <thead><tr>
            <th>ID</th><th>Назва</th><th>Категорія</th><th>Бренд</th>
            <th>Ціна</th><th>Запас</th><th>Дії</th>
          </tr></thead>
          <tbody>
            {filtered.map(c => (
              <tr key={c.id}>
                <td style={{color:'var(--muted)'}}>{c.id}</td>
                <td style={{fontWeight:500,maxWidth:260}}>{c.name}</td>
                <td><span style={{background:'var(--accent-lt)',color:'var(--accent)',padding:'2px 8px',borderRadius:4,fontSize:11,fontWeight:700}}>{c.category}</span></td>
                <td>{c.brand}</td>
                <td style={{fontWeight:700,color:'var(--green)'}}>{Number(c.price).toLocaleString('uk-UA')} ₴</td>
                <td>{c.stockQuantity}</td>
                <td>
                  <div style={{display:'flex',gap:6}}>
                    <button className="btn btn-sm btn-secondary" onClick={() => onEdit(c)}>✏️</button>
                    <button className="btn btn-sm btn-danger" onClick={() => onDelete(c.id)}>🗑</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

/* ── ЗАМОВЛЕННЯ ── */
function OrdersTab({ orders, onStatusChange, onDelete, onDeleteAll }) {
  const cancelled = orders.filter(o => o.status === 'CANCELLED').length
  return (
    <div className="panel">
      <div className={styles.tabHeader}>
        <div style={{fontWeight:700,fontSize:16}}>Замовлення ({orders.length})</div>
        {cancelled > 0 && (
          <button className="btn btn-danger btn-sm" onClick={onDeleteAll}>
            🗑 Видалити скасовані ({cancelled})
          </button>
        )}
      </div>
      <div className={styles.tableWrap}>
        <table className={styles.table}>
          <thead><tr>
            <th>#</th><th>Клієнт</th><th>Дата</th><th>Сума</th><th>Статус</th><th>Змінити статус</th><th></th>
          </tr></thead>
          <tbody>
            {orders.map(o => (
              <tr key={o.id}>
                <td><strong>#{o.id}</strong></td>
                <td>
                  <div style={{fontWeight:500}}>{o.userName}</div>
                  <div style={{fontSize:11,color:'var(--muted)'}}>{o.userEmail}</div>
                </td>
                <td>{o.orderDate ? new Date(o.orderDate).toLocaleDateString('uk-UA') : '—'}</td>
                <td style={{fontWeight:700,color:'var(--green)'}}>{Number(o.totalAmount).toLocaleString('uk-UA')} ₴</td>
                <td><span className={`status-badge status-${o.status}`}>{STATUS_LABEL[o.status]}</span></td>
                <td>
                  <select className="form-input" style={{padding:'6px 10px',fontSize:12,width:160}}
                    value={o.status}
                    onChange={e => onStatusChange(o.id, e.target.value)}>
                    {ALL_STATUSES.map(s => (
                      <option key={s} value={s}>{STATUS_LABEL[s]}</option>
                    ))}
                  </select>
                </td>
                <td>
                  {o.status === 'CANCELLED' && (
                    <button className="btn btn-sm btn-danger" onClick={() => onDelete(o.id)}>🗑</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

/* ── КОРИСТУВАЧІ ── */
function UsersTab({ users }) {
  return (
    <div className="panel">
      <div className={styles.tabHeader}>
        <div style={{fontWeight:700,fontSize:16}}>Користувачі ({users.length})</div>
      </div>
      <div className={styles.tableWrap}>
        <table className={styles.table}>
          <thead><tr>
            <th>ID</th><th>Ім'я</th><th>Email</th><th>Роль</th><th>Зареєстровано</th>
          </tr></thead>
          <tbody>
            {users.map(u => (
              <tr key={u.id}>
                <td style={{color:'var(--muted)'}}>{u.id}</td>
                <td style={{fontWeight:500}}>{u.firstName} {u.lastName}</td>
                <td>{u.email}</td>
                <td>
                  <span style={{
                    background: u.role==='ADMIN' ? 'var(--accent-lt)' : 'var(--surface2)',
                    color:      u.role==='ADMIN' ? 'var(--accent)'    : 'var(--muted)',
                    padding:'2px 8px',borderRadius:4,fontSize:11,fontWeight:700
                  }}>{u.role}</span>
                </td>
                <td style={{color:'var(--muted)',fontSize:12}}>
                  {u.createdAt ? new Date(u.createdAt).toLocaleDateString('uk-UA') : '—'}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
