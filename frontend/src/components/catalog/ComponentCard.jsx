import { useState } from 'react'
import styles from './ComponentCard.module.css'

const CAT_ICON = {
  CPU: '💻', MOTHERBOARD: '🟪', GPU: '🎮', RAM: '💾',
  PSU: '⚡', SSD: '💿', COOLER: '❄️', CASE: '📦', MONITOR: '🖥️',
}

export default function ComponentCard({ component, onAdd }) {
  const [imgError, setImgError] = useState(false)
  const { id, name, brand, category, price, description,
          socketType, ramType, powerConsumptionW, powerCapacityW, imageUrl, stockQuantity } = component

  const specParts = []
  if (brand)             specParts.push(brand)
  if (socketType)        specParts.push('Сокет: ' + socketType)
  if (ramType)           specParts.push(ramType)
  if (powerConsumptionW) specParts.push(powerConsumptionW + 'W TDP')
  if (powerCapacityW)    specParts.push(powerCapacityW + 'W')

  const formatted = Number(price).toLocaleString('uk-UA')
  const inStock   = stockQuantity > 0

  return (
    <div className={styles.card}>
      <div className={styles.img}>
        {!imgError && imageUrl
          ? <img src={imageUrl} alt={name} onError={() => setImgError(true)} />
          : <span className={styles.icon}>{CAT_ICON[category] || '🖥️'}</span>
        }
      </div>

      <div className={styles.info}>
        <div className={styles.catTag}>{category}</div>
        <div className={styles.name}>{name}</div>
        {description && <div className={styles.desc}>{description}</div>}
        {specParts.length > 0 && (
          <div className={styles.specs}>{specParts.join(' · ')}</div>
        )}
        <div className={`${styles.stock} ${inStock ? styles.inStock : styles.outStock}`}>
          {inStock ? `В наявності: ${stockQuantity} шт.` : 'Немає в наявності'}
        </div>
      </div>

      <div className={styles.right}>
        <div className={styles.price}>{formatted} ₴</div>
        <button
          className={styles.addBtn}
          onClick={() => onAdd(id)}
          disabled={!inStock}
        >
          + Додати
        </button>
      </div>
    </div>
  )
}
