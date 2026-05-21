import styles from './CategorySidebar.module.css'

const CATEGORIES = [
  { key: 'ALL',         label: 'Всі деталі' },
  { key: 'CPU',         label: 'Процесори' },
  { key: 'MOTHERBOARD', label: 'Мат. плати' },
  { key: 'GPU',         label: 'Відеокарти' },
  { key: 'RAM',         label: "Пам'ять RAM" },
  { key: 'PSU',         label: 'Блоки живлення' },
  { key: 'SSD',         label: 'Накопичувачі' },
  { key: 'COOLER',      label: 'Охолодження' },
  { key: 'CASE',        label: 'Корпуси' },
  { key: 'MONITOR',     label: 'Монітори' },
]

export default function CategorySidebar({ active, components, onSelect }) {
  function count(key) {
    if (key === 'ALL') return components.length
    return components.filter(c => c.category === key).length
  }

  return (
    <aside className="panel">
      <div className="panel-head">Категорії</div>
      <div className={styles.list}>
        {CATEGORIES.map(cat => (
          <div
            key={cat.key}
            className={`${styles.item} ${active === cat.key ? styles.active : ''}`}
            onClick={() => onSelect(cat.key)}
          >
            {cat.label}
            <span className={styles.count}>{count(cat.key)}</span>
          </div>
        ))}
      </div>
    </aside>
  )
}
