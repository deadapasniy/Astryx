import { createContext, useContext, useState, useCallback } from 'react'
import Toast from '../components/Toast'

const ToastContext = createContext()

export function ToastProvider({ children }) {
  const [toast, setToast] = useState(null)

  const show = useCallback((message, ok = true) => {
    setToast({ message, ok, key: Date.now() })
  }, [])

  return (
    <ToastContext.Provider value={show}>
      {children}
      {toast && <Toast key={toast.key} message={toast.message} ok={toast.ok} onDone={() => setToast(null)} />}
    </ToastContext.Provider>
  )
}

export function useToast() {
  return useContext(ToastContext)
}
