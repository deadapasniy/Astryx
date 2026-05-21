import styles from './BuildPanel.module.css'

export default function BuildPanel({ build, onRemove, onOrder }) {
  const components = build?.components || []
  const total      = Number(build?.totalPrice || 0).toLocaleString('uk-UA')

  return (
    <aside className={`panel ${styles.sticky}`}>
      <div className="panel-head">Поточна збірка</div>

      <div className={styles.slots}>
        {components.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">🖥️</div>
            <div className="empty-text">Збірка порожня</div>
          </div>
        ) : components.map(comp => (
          <BuildSlot key={comp.id} comp={comp} onRemove={onRemove} />
        ))}
      </div>

      <div className={styles.totalRow}>
        <span className={styles.totalLabel}>Разом</span>
        <span className={styles.totalAmount}>{total} ₴</span>
      </div>

      <div className={styles.orderWrap}>
        <button className={styles.orderBtn} onClick={onOrder}>
          Оформити замовлення
        </button>
      </div>
    </aside>
  )
}

function BuildSlot({ comp, onRemove }) {
  const price = Number(comp.price).toLocaleString('uk-UA')
  return (
    <div className={styles.slot}>
      <div className={styles.dot} />
      <div className={styles.slotBody}>
        <div className={styles.slotCat}>{comp.category}</div>
        <div className={styles.slotName} title={comp.name}>{comp.name}</div>
      </div>
      <div className={styles.slotPrice}>{price} ₴</div>
      <button className={styles.remove} onClick={() => onRemove(comp.id)} title="Видалити">✕</button>
    </div>
  )
}
