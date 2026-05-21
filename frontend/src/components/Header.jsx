import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import ThemeSlider from './ThemeSlider'
import styles from './Header.module.css'

export default function Header({ onOpenAuth }) {
  const { user, logout } = useAuth()
  const showToast        = useToast()
  const navigate         = useNavigate()

  async function handleLogout() {
    await logout()
    showToast('Ви вийшли з акаунту', true)
    navigate('/')
  }

  const initials = user
    ? (user.firstName[0] + (user.lastName?.[0] || '')).toUpperCase()
    : '?'

  return (
    <header className={styles.header}>
      <Link to="/" className={styles.logo}>
        Astryx <span>конфігуратор ПК</span>
      </Link>

      <div className={styles.right}>
        {user ? (
          <>
            <Link to="/profile" className={styles.userChip} title="Профіль">
              {user.photoUrl
                ? <img src={user.photoUrl} alt="" className={styles.avatar} referrerPolicy="no-referrer" />
                : <div className={styles.avatarInitials}>{initials}</div>
              }
              <span>{user.firstName} {user.lastName}</span>
            </Link>

            {user.role === 'ADMIN' && (
              <Link to="/admin" className="btn btn-secondary btn-sm">Адмінка</Link>
            )}

            <button className="btn btn-ghost btn-sm" onClick={handleLogout}>Вийти</button>
          </>
        ) : (
          <>
            <button className="btn btn-ghost btn-sm"    onClick={() => onOpenAuth('login')}>Увійти</button>
            <button className="btn btn-primary btn-sm"  onClick={() => onOpenAuth('register')}>Реєстрація</button>
          </>
        )}

        <ThemeSlider />
      </div>
    </header>
  )
}
