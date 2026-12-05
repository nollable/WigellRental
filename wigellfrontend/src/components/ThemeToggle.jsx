import { useEffect, useState } from 'react'
import '../styles/ThemeToggle.css'

const STORAGE_KEY = 'theme'
const THEME_COLORS = { light: '#ffffff', dark: '#11151c' }

function applyTheme(theme) {
  const root = document.documentElement

  // Tillfällig klass som tonar över alla färger mjukt
  root.classList.add('theme-transition')
  root.dataset.theme = theme
  root.dataset.mode = theme
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute('content', THEME_COLORS[theme])
  window.setTimeout(() => root.classList.remove('theme-transition'), 350)
}

export default function ThemeToggle() {
  // index.html har redan satt rätt tema innan React startade
  const [theme, setTheme] = useState(() =>
    document.documentElement.dataset.theme === 'dark' ? 'dark' : 'light',
  )

  // Följ systemets inställning så länge användaren inte valt själv
  useEffect(() => {
    const media = window.matchMedia('(prefers-color-scheme: dark)')
    const onChange = (e) => {
      if (localStorage.getItem(STORAGE_KEY)) return
      const next = e.matches ? 'dark' : 'light'
      applyTheme(next)
      setTheme(next)
    }
    media.addEventListener('change', onChange)
    return () => media.removeEventListener('change', onChange)
  }, [])

  const toggle = () => {
    const next = theme === 'dark' ? 'light' : 'dark'
    localStorage.setItem(STORAGE_KEY, next)
    applyTheme(next)
    setTheme(next)
  }

  const isDark = theme === 'dark'

  return (
    <button
      type="button"
      className="theme-toggle"
      onClick={toggle}
      aria-label={isDark ? 'Byt till ljust tema' : 'Byt till mörkt tema'}
      title={isDark ? 'Ljust tema' : 'Mörkt tema'}
    >
      {/* Solen morfar till en måne: en maskcirkel glider in och strålarna drar sig undan */}
      <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
        <mask id="theme-toggle-mask">
          <rect width="24" height="24" fill="white" />
          <circle className="theme-toggle-cutout" cx="24" cy="4" r="7" fill="black" />
        </mask>
        <circle
          className="theme-toggle-core"
          cx="12"
          cy="12"
          r="5"
          fill="currentColor"
          mask="url(#theme-toggle-mask)"
        />
        <g
          className="theme-toggle-rays"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
        >
          <line x1="12" y1="1.5" x2="12" y2="3.5" />
          <line x1="12" y1="20.5" x2="12" y2="22.5" />
          <line x1="1.5" y1="12" x2="3.5" y2="12" />
          <line x1="20.5" y1="12" x2="22.5" y2="12" />
          <line x1="4.6" y1="4.6" x2="6" y2="6" />
          <line x1="18" y1="18" x2="19.4" y2="19.4" />
          <line x1="4.6" y1="19.4" x2="6" y2="18" />
          <line x1="18" y1="6" x2="19.4" y2="4.6" />
        </g>
      </svg>
    </button>
  )
}
