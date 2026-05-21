import { render, screen, fireEvent } from '@testing-library/react'
import { describe, it, expect, vi } from 'vitest'
import ComponentCard from '../components/catalog/ComponentCard'

const mockComponent = {
  id: 1,
  name: 'Intel Core i5-13400F',
  brand: 'Intel',
  category: 'CPU',
  price: 8500,
  description: '6P+4E ядер, 16 потоків, до 4.6 GHz',
  socketType: 'LGA1700',
  ramType: null,
  powerConsumptionW: 65,
  powerCapacityW: null,
  imageUrl: null,
  stockQuantity: 10,
}

describe('ComponentCard', () => {
  it('відображає назву компонента', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    expect(screen.getByText('Intel Core i5-13400F')).toBeInTheDocument()
  })

  it('відображає ціну', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    expect(screen.getByText(/8\s*500/)).toBeInTheDocument()
  })

  it('відображає категорію', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    expect(screen.getByText('CPU')).toBeInTheDocument()
  })

  it('відображає опис', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    expect(screen.getByText(/6P\+4E ядер/)).toBeInTheDocument()
  })

  it('кнопка "Додати" активна при наявності товару', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    const btn = screen.getByText('+ Додати')
    expect(btn).not.toBeDisabled()
  })

  it('кнопка "Додати" неактивна при відсутності товару', () => {
    const outOfStock = { ...mockComponent, stockQuantity: 0 }
    render(<ComponentCard component={outOfStock} onAdd={vi.fn()} />)
    const btn = screen.getByText('+ Додати')
    expect(btn).toBeDisabled()
  })

  it('викликає onAdd з правильним id при кліку', () => {
    const onAdd = vi.fn()
    render(<ComponentCard component={mockComponent} onAdd={onAdd} />)
    fireEvent.click(screen.getByText('+ Додати'))
    expect(onAdd).toHaveBeenCalledWith(1)
  })

  it('показує статус "В наявності" для товару в наявності', () => {
    render(<ComponentCard component={mockComponent} onAdd={vi.fn()} />)
    expect(screen.getByText(/В наявності/)).toBeInTheDocument()
  })

  it('показує "Немає в наявності" при нульовому запасі', () => {
    const outOfStock = { ...mockComponent, stockQuantity: 0 }
    render(<ComponentCard component={outOfStock} onAdd={vi.fn()} />)
    expect(screen.getByText('Немає в наявності')).toBeInTheDocument()
  })
})
