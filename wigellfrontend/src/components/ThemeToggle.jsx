import { useEffect, useRef, useState } from 'react'
import { CheckIcon, PaletteIcon } from './Icons'
import {
  AUTO,
  THEMES,
  applyTheme,
  findTheme,
  loadChoice,
  resolveTheme,
  saveChoice,
} from '../themes'
import '../styles/ThemeToggle.css'

// "Automatiskt" visas med ljusa och mörka temats bakgrund sida vid sida
const OPTIONS = [
  {
    id: AUTO,
    label: 'Automatiskt',
    hint: 'Följer systemet',
    swatch: [findTheme('light').swatch[0], findTheme('dark').swatch[0], '#3a7afe'],
  },
  ...THEMES,
]

// Temaväljare i headern: palettknapp som öppnar en meny med alla teman
export default function ThemeToggle() {
  // index.html har redan satt rätt tema innan React startade
  const [choice, setChoice] = useState(loadChoice)
  const [open, setOpen] = useState(false)
  const ref = useRef(null)
  const triggerRef = useRef(null)
  const itemRefs = useRef([])

  // Följ systemets inställning så länge användaren valt "Automatiskt"
  useEffect(() => {
    if (choice !== AUTO) return
    const media = window.matchMedia('(prefers-color-scheme: dark)')
    const onChange = () => applyTheme(resolveTheme(AUTO))
    media.addEventListener('change', onChange)
    return () => media.removeEventListener('change', onChange)
  }, [choice])

  // Stäng vid klick utanför eller Escape
  useEffect(() => {
    if (!open) return
    const onPointer = (e) => {
      if (!ref.current?.contains(e.target)) setOpen(false)
    }
    const onKey = (e) => {
      if (e.key === 'Escape') {
        setOpen(false)
        triggerRef.current?.focus()
      }
    }
    document.addEventListener('pointerdown', onPointer)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('pointerdown', onPointer)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  // Flytta fokus till det valda temat när menyn öppnas
  useEffect(() => {
    if (!open) return
    const index = OPTIONS.findIndex((o) => o.id === choice)
    itemRefs.current[Math.max(index, 0)]?.focus()
  }, [open, choice])

  const select = (id) => {
    saveChoice(id)
    applyTheme(resolveTheme(id))
    setChoice(id)
    setOpen(false)
    triggerRef.current?.focus()
  }

  // Piltangenter, Home och End mellan alternativen
  const onMenuKeyDown = (e) => {
    const items = itemRefs.current
    const current = items.indexOf(document.activeElement)
    const last = items.length - 1
    let next
    if (e.key === 'ArrowDown') next = current >= last ? 0 : current + 1
    else if (e.key === 'ArrowUp') next = current <= 0 ? last : current - 1
    else if (e.key === 'Home') next = 0
    else if (e.key === 'End') next = last
    else if (e.key === 'Tab') setOpen(false)
    if (next !== undefined) {
      e.preventDefault()
      items[next]?.focus()
    }
  }

  const current = OPTIONS.find((o) => o.id === choice)

  return (
    <div className="theme-picker" ref={ref}>
      <button
        type="button"
        ref={triggerRef}
        className="theme-toggle"
        aria-haspopup="menu"
        aria-expanded={open}
        aria-label={`Välj tema (nu: ${current.label})`}
        title="Välj tema"
        onClick={() => setOpen((o) => !o)}
      >
        <PaletteIcon size={20} />
      </button>

      {open && (
        <div className="theme-menu" role="menu" aria-label="Tema" onKeyDown={onMenuKeyDown}>
          <p className="theme-menu-title">Tema</p>
          {OPTIONS.map((option, i) => {
            const selected = option.id === choice
            return (
              <button
                key={option.id}
                type="button"
                role="menuitemradio"
                aria-checked={selected}
                tabIndex={-1}
                ref={(el) => (itemRefs.current[i] = el)}
                className="theme-menu-item"
                onClick={() => select(option.id)}
              >
                <span className="theme-swatch" aria-hidden="true">
                  {option.swatch.map((color, j) => (
                    <span key={j} style={{ background: color }} />
                  ))}
                </span>
                <span className="theme-menu-label">
                  {option.label}
                  {option.hint && <small>{option.hint}</small>}
                </span>
                {selected && <CheckIcon size={18} className="theme-menu-check" />}
              </button>
            )
          })}
        </div>
      )}
    </div>
  )
}
