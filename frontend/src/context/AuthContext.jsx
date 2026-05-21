import { createContext, useContext, useState, useEffect } from 'react'
import { api } from '../api/client'

const AuthContext = createContext()

export function AuthProvider({ children }) {
  const [user, setUser]       = useState(() => {
    try { return JSON.parse(localStorage.getItem('astryxUser')) } catch { return null }
  })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/api/auth/me').then(async r => {
      if (r.ok) {
        const u = await r.json()
        setUser(u)
        localStorage.setItem('astryxUser', JSON.stringify(u))
      } else {
        localStorage.removeItem('astryxUser')
        setUser(null)
      }
    }).catch(() => {
      // offline fallback: keep localStorage user
    }).finally(() => setLoading(false))
  }, [])

  async function login(email, password) {
    const r = await api.post('/api/auth/login', { email, password })
    if (r.ok) {
      const u = await r.json()
      setUser(u)
      localStorage.setItem('astryxUser', JSON.stringify(u))
      return { ok: true, user: u }
    }
    return { ok: false, message: await r.text() }
  }

  async function register(data) {
    const r = await api.post('/api/auth/register', data)
    if (r.ok) {
      const u = await r.json()
      setUser(u)
      localStorage.setItem('astryxUser', JSON.stringify(u))
      return { ok: true, user: u }
    }
    return { ok: false, message: await r.text() }
  }

  async function logout() {
    try { await api.post('/api/auth/logout') } catch {}
    localStorage.removeItem('astryxUser')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
