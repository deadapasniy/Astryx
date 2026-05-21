import { useEffect, useState } from 'react'
import styles from './Toast.module.css'

export default function Toast({ message, ok, onDone }) {
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    requestAnimationFrame(() => setVisible(true))
    const t = setTimeout(() => {
      setVisible(false)
      setTimeout(onDone, 300)
    }, 3200)
    return () => clearTimeout(t)
  }, [])

  return (
    <div className={`${styles.toast} ${visible ? styles.show : ''} ${ok ? styles.ok : styles.err}`}>
      {message}
    </div>
  )
}
