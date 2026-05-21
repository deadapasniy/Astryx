import { useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import styles from './AuthModal.module.css'

export default function AuthModal({ tab: initialTab, onClose }) {
  const [tab, setTab]         = useState(initialTab || 'login')
  const [loginErr, setLoginErr]       = useState('')
  const [regErr,   setRegErr]         = useState('')
  const [loading,  setLoading]        = useState(false)

  const { login, register } = useAuth()
  const showToast = useToast()

  const [loginForm, setLoginForm] = useState({ email: '', password: '' })
  const [regForm,   setRegForm]   = useState({ firstName: '', lastName: '', email: '', password: '' })

  function switchTab(t) {
    setTab(t); setLoginErr(''); setRegErr('')
  }

  async function handleLogin(e) {
    e.preventDefault()
    if (!loginForm.email || !loginForm.password) { setLoginErr('Заповніть всі поля'); return }
    setLoading(true)
    const r = await login(loginForm.email, loginForm.password)
    setLoading(false)
    if (r.ok) {
      showToast('Ласкаво просимо, ' + r.user.firstName + '!', true)
      onClose()
    } else {
      setLoginErr(r.message || 'Помилка входу')
    }
  }

  async function handleRegister(e) {
    e.preventDefault()
    const { firstName, lastName, email, password } = regForm
    if (!firstName || !lastName || !email || !password) { setRegErr('Заповніть всі поля'); return }
    setLoading(true)
    const r = await register({ firstName, lastName, email, password })
    setLoading(false)
    if (r.ok) {
      showToast('Акаунт створено! Ласкаво просимо!', true)
      onClose()
    } else {
      setRegErr(r.message || 'Помилка реєстрації')
    }
  }

  return (
    <div className="modal-overlay open" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <button className="modal-close" onClick={onClose}>✕</button>

        <div className={styles.tabs}>
          <button className={`${styles.tab} ${tab === 'login'    ? styles.active : ''}`} onClick={() => switchTab('login')}>Вхід</button>
          <button className={`${styles.tab} ${tab === 'register' ? styles.active : ''}`} onClick={() => switchTab('register')}>Реєстрація</button>
        </div>

        {tab === 'login' ? (
          <form onSubmit={handleLogin}>
            <div className="form-group">
              <label className="form-label">Email</label>
              <input className="form-input" type="email" value={loginForm.email}
                onChange={e => setLoginForm(f => ({...f, email: e.target.value}))}
                placeholder="your@email.com" autoFocus />
            </div>
            <div className="form-group">
              <label className="form-label">Пароль</label>
              <input className="form-input" type="password" value={loginForm.password}
                onChange={e => setLoginForm(f => ({...f, password: e.target.value}))}
                placeholder="••••••••" />
            </div>
            {loginErr && <div className="form-error show">{loginErr}</div>}

            <button className="btn btn-primary" style={{width:'100%',justifyContent:'center',padding:'11px'}}
              type="submit" disabled={loading}>
              {loading ? 'Вхід...' : 'Увійти'}
            </button>

            <GoogleLoginButton />

            <div className={styles.hint}>
              Підказка: <strong>test@astryx.com</strong> / <strong>test123</strong>
            </div>
          </form>
        ) : (
          <form onSubmit={handleRegister}>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Ім'я</label>
                <input className="form-input" type="text" value={regForm.firstName}
                  onChange={e => setRegForm(f => ({...f, firstName: e.target.value}))}
                  placeholder="Іван" autoFocus />
              </div>
              <div className="form-group">
                <label className="form-label">Прізвище</label>
                <input className="form-input" type="text" value={regForm.lastName}
                  onChange={e => setRegForm(f => ({...f, lastName: e.target.value}))}
                  placeholder="Петренко" />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Email</label>
              <input className="form-input" type="email" value={regForm.email}
                onChange={e => setRegForm(f => ({...f, email: e.target.value}))}
                placeholder="your@email.com" />
            </div>
            <div className="form-group">
              <label className="form-label">Пароль (мін. 6 символів)</label>
              <input className="form-input" type="password" value={regForm.password}
                onChange={e => setRegForm(f => ({...f, password: e.target.value}))}
                placeholder="••••••••" />
            </div>
            {regErr && <div className="form-error show">{regErr}</div>}

            <button className="btn btn-primary" style={{width:'100%',justifyContent:'center',padding:'11px'}}
              type="submit" disabled={loading}>
              {loading ? 'Реєстрація...' : 'Зареєструватись'}
            </button>

            <GoogleLoginButton />
          </form>
        )}
      </div>
    </div>
  )
}

function GoogleLoginButton() {
  return (
    <a href="/oauth2/authorization/google" className={`btn btn-ghost ${styles.googleBtn}`}
       style={{width:'100%',justifyContent:'center',marginTop:'10px'}}>
      <svg width="18" height="18" viewBox="0 0 18 18" fill="none">
        <path d="M17.64 9.2c0-.637-.057-1.251-.164-1.84H9v3.481h4.844a4.14 4.14 0 01-1.796 2.716v2.259h2.908c1.702-1.567 2.684-3.875 2.684-6.615z" fill="#4285F4"/>
        <path d="M9 18c2.43 0 4.467-.806 5.956-2.18l-2.908-2.259c-.806.54-1.837.86-3.048.86-2.344 0-4.328-1.584-5.036-3.711H.957v2.332A8.997 8.997 0 009 18z" fill="#34A853"/>
        <path d="M3.964 10.71A5.41 5.41 0 013.682 9c0-.593.102-1.17.282-1.71V4.958H.957A8.996 8.996 0 000 9c0 1.452.348 2.827.957 4.042l3.007-2.332z" fill="#FBBC05"/>
        <path d="M9 3.58c1.321 0 2.508.454 3.44 1.345l2.582-2.58C13.463.891 11.426 0 9 0A8.997 8.997 0 00.957 4.958L3.964 7.29C4.672 5.163 6.656 3.58 9 3.58z" fill="#EA4335"/>
      </svg>
      Увійти через Google
    </a>
  )
}
