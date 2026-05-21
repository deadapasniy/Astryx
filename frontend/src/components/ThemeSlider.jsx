import { useTheme } from '../context/ThemeContext'
import styles from './ThemeSlider.module.css'

export default function ThemeSlider() {
  const { dark, toggle } = useTheme()

  return (
    <label className={styles.slider} title={dark ? 'Увімкнути світлу тему' : 'Увімкнути темну тему'}>
      <span className={styles.icon}>{dark ? '☀️' : '🌙'}</span>
      <div className={`${styles.track} ${dark ? styles.on : ''}`} onClick={toggle}>
        <div className={styles.thumb} />
      </div>
    </label>
  )
}
