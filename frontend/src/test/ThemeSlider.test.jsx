import { render, screen, fireEvent } from '@testing-library/react'
import { describe, it, expect, vi, beforeEach } from 'vitest'
import ThemeSlider from '../components/ThemeSlider'
import { ThemeContext } from '../context/ThemeContext'

// Use a wrapper that provides ThemeContext directly for isolation
function renderWithTheme(dark, toggle) {
  return render(
    <ThemeContext.Provider value={{ dark, toggle }}>
      <ThemeSlider />
    </ThemeContext.Provider>
  )
}

describe('ThemeSlider', () => {
  it('показує 🌙 при світлій темі', () => {
    renderWithTheme(false, vi.fn())
    expect(screen.getByText('🌙')).toBeInTheDocument()
  })

  it('показує ☀️ при темній темі', () => {
    renderWithTheme(true, vi.fn())
    expect(screen.getByText('☀️')).toBeInTheDocument()
  })

  it('викликає toggle при кліку на треку', () => {
    const toggle = vi.fn()
    const { container } = renderWithTheme(false, toggle)
    fireEvent.click(container.querySelector('[class*="track"]'))
    expect(toggle).toHaveBeenCalledOnce()
  })
})
