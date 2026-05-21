import { useState, useEffect, useCallback, useMemo, useRef } from 'react'
import { useLocation } from 'react-router-dom'
import { api, getJson } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import Header           from '../components/Header'
import CategorySidebar  from '../components/catalog/CategorySidebar'
import ComponentCard    from '../components/catalog/ComponentCard'
import BuildPanel       from '../components/build/BuildPanel'
import AuthModal        from '../components/auth/AuthModal'
import CheckoutModal    from '../components/checkout/CheckoutModal'
import styles from './HomePage.module.css'

const CAT_NAMES = {
  ALL: 'Всі деталі', CPU: 'Процесори', MOTHERBOARD: 'Материнські плати',
  GPU: 'Відеокарти', RAM: "Пам'ять RAM", PSU: 'Блоки живлення',
  SSD: 'Накопичувачі', COOLER: 'Охолодження', CASE: 'Корпуси', MONITOR: 'Монітори',
}

export default function HomePage() {
  const [components, setComponents] = useState([])
  const [activeCat,  setActiveCat]  = useState('ALL')
  const [build,      setBuild]      = useState(null)
  const [loading,    setLoading]    = useState(true)

  const [authModal,    setAuthModal]    = useState(null)
  const [checkoutOpen, setCheckoutOpen] = useState(false)

  const [search,   setSearch]   = useState('')
  const [priceMin, setPriceMin] = useState('')
  const [priceMax, setPriceMax] = useState('')
  const [sortBy,   setSortBy]   = useState('default')

  const { user, setUser } = useAuth()
  const showToast = useToast()
  const location  = useLocation()

  // Handle OAuth2 redirect
  useEffect(() => {
    const params = new URLSearchParams(location.search)
    if (params.get('oauth') === 'success') {
      api.get('/api/auth/me').then(async r => {
        if (r.ok) {
          const u = await r.json()
          setUser(u)
          localStorage.setItem('astryxUser', JSON.stringify(u))
          showToast('Ласкаво просимо, ' + u.firstName + '! (Google)', true)
        }
      })
      window.history.replaceState({}, '', '/')
    } else if (params.get('oauth') === 'error') {
      showToast('Помилка входу через Google', false)
      window.history.replaceState({}, '', '/')
    }
  }, [])

  useEffect(() => {
    async function init() {
      try {
        const [buildRes, compsRes] = await Promise.all([
          api.post('/api/builds/create'),
          getJson('/api/components'),
        ])
        if (buildRes.ok) setBuild(await buildRes.json())
        setComponents(compsRes)
      } catch {
        showToast('Не вдалось підключитись до сервера', false)
      } finally {
        setLoading(false)
      }
    }
    init()
  }, [])

  const addComponent = useCallback(async (compId) => {
    if (!build) { showToast('Збірка не ініціалізована', false); return }
    const r = await api.post(`/api/builds/${build.id}/add-component/${compId}`)
    if (r.ok) {
      setBuild(await r.json())
      showToast('Компонент додано до збірки', true)
    } else {
      showToast(await r.text(), false)
    }
  }, [build])

  const removeComponent = useCallback(async (compId) => {
    if (!build) return
    const r = await api.delete(`/api/builds/${build.id}/remove-component/${compId}`)
    if (r.ok) {
      setBuild(await r.json())
      showToast('Компонент видалено зі збірки', true)
    } else {
      showToast(await r.text(), false)
    }
  }, [build])

  function handleOrder() {
    if (!user) { setAuthModal('login'); showToast('Увійдіть, щоб оформити замовлення', false); return }
    if (!build?.components?.length) { showToast('Збірка порожня — додайте компоненти', false); return }
    setCheckoutOpen(true)
  }

  const visible = useMemo(() => {
    let list = activeCat === 'ALL' ? components : components.filter(c => c.category === activeCat)
    if (search.trim()) {
      const q = search.toLowerCase()
      list = list.filter(c => c.name.toLowerCase().includes(q) || c.brand.toLowerCase().includes(q))
    }
    if (priceMin !== '') list = list.filter(c => Number(c.price) >= Number(priceMin))
    if (priceMax !== '') list = list.filter(c => Number(c.price) <= Number(priceMax))
    if (sortBy === 'price_asc')  list = [...list].sort((a, b) => Number(a.price) - Number(b.price))
    if (sortBy === 'price_desc') list = [...list].sort((a, b) => Number(b.price) - Number(a.price))
    if (sortBy === 'name_asc')   list = [...list].sort((a, b) => a.name.localeCompare(b.name, 'uk'))
    return list
  }, [components, activeCat, search, priceMin, priceMax, sortBy])

  return (
    <>
      <Header onOpenAuth={setAuthModal} />

      <div className={styles.page}>
        <CategorySidebar
          active={activeCat}
          components={components}
          onSelect={setActiveCat}
        />

        <div className={styles.main}>
          <div className={styles.catHeader}>
            <div className={styles.catTitle}>{CAT_NAMES[activeCat] || activeCat}</div>
            <div className={styles.catCount}>{visible.length} позицій</div>
          </div>

          <div className={styles.filterBar}>
            <div className={styles.filterSearch}>
              <span className={styles.searchIcon}>
                <svg width="15" height="15" viewBox="0 0 20 20" fill="none">
                  <circle cx="8.5" cy="8.5" r="5.5" stroke="currentColor" strokeWidth="2"/>
                  <path d="M13 13l3.5 3.5" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                </svg>
              </span>
              <input
                className={styles.searchInput}
                placeholder="Пошук за назвою або брендом..."
                value={search}
                onChange={e => setSearch(e.target.value)}
              />
            </div>

            <div className={styles.filterGroup}>
              <span className={styles.filterLabel}>Ціна, ₴</span>
              <div className={styles.priceRange}>
                <input
                  className={styles.priceInput}
                  type="number" min="0" placeholder="від"
                  value={priceMin}
                  onChange={e => setPriceMin(e.target.value)}
                />
                <span className={styles.priceDash}>—</span>
                <input
                  className={styles.priceInput}
                  type="number" min="0" placeholder="до"
                  value={priceMax}
                  onChange={e => setPriceMax(e.target.value)}
                />
              </div>
            </div>

            <div className={styles.filterGroup}>
              <span className={styles.filterLabel}>Сортування</span>
              <SortSelect
                value={sortBy}
                onChange={setSortBy}
                options={[
                  { value: 'default',    label: 'За замовчуванням' },
                  { value: 'price_asc',  label: 'Ціна: від дешевих' },
                  { value: 'price_desc', label: 'Ціна: від дорогих' },
                  { value: 'name_asc',   label: 'Назва: А → Я' },
                ]}
                styles={styles}
              />
            </div>

            {(search || priceMin || priceMax || sortBy !== 'default') && (
              <button className={styles.resetBtn} onClick={() => {
                setSearch(''); setPriceMin(''); setPriceMax(''); setSortBy('default')
              }}>
                <svg width="10" height="10" viewBox="0 0 10 10" fill="none">
                  <path d="M1 1l8 8M9 1L1 9" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"/>
                </svg>
                Скинути
              </button>
            )}
          </div>

          {loading ? (
            <div className="loader">
              <div className="dot"/><div className="dot"/><div className="dot"/>
              <span style={{marginLeft:6}}>Завантаження...</span>
            </div>
          ) : visible.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon">📦</div>
              <div className="empty-text">У цій категорії поки нічого немає</div>
            </div>
          ) : (
            <div className={styles.catalog}>
              {visible.map(c => (
                <ComponentCard key={c.id} component={c} onAdd={addComponent} />
              ))}
            </div>
          )}
        </div>

        <BuildPanel build={build} onRemove={removeComponent} onOrder={handleOrder} />
      </div>

      {authModal && <AuthModal tab={authModal} onClose={() => setAuthModal(null)} />}
      {checkoutOpen && (
        <CheckoutModal
          build={build}
          onClose={() => setCheckoutOpen(false)}
          onSuccess={() => {}}
        />
      )}
    </>
  )
}

function SortSelect({ value, onChange, options, styles }) {
  const [open, setOpen] = useState(false)
  const ref = useRef(null)

  useEffect(() => {
    function onClickOutside(e) {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false)
    }
    document.addEventListener('mousedown', onClickOutside)
    return () => document.removeEventListener('mousedown', onClickOutside)
  }, [])

  const current = options.find(o => o.value === value)

  return (
    <div className={styles.selectWrap} ref={ref}>
      <button
        type="button"
        className={`${styles.sortSelect} ${open ? styles.sortSelectOpen : ''}`}
        onClick={() => setOpen(o => !o)}
      >
        <span>{current?.label}</span>
        <svg
          className={`${styles.selectArrow} ${open ? styles.selectArrowOpen : ''}`}
          width="12" height="12" viewBox="0 0 12 12" fill="none"
        >
          <path d="M2 4l4 4 4-4" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"/>
        </svg>
      </button>
      {open && (
        <div className={styles.dropdown}>
          {options.map(opt => (
            <div
              key={opt.value}
              className={`${styles.dropdownItem} ${opt.value === value ? styles.dropdownItemActive : ''}`}
              onClick={() => { onChange(opt.value); setOpen(false) }}
            >
              {opt.value === value && (
                <svg width="12" height="12" viewBox="0 0 12 12" fill="none" style={{flexShrink:0}}>
                  <path d="M2 6l3 3 5-5" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"/>
                </svg>
              )}
              {opt.label}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
