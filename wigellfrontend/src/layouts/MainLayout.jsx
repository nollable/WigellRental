import { useState } from 'react'
import Navigation from '../components/Navigation'
import Promos from '../components/Promos'
import KonamiCar from '../components/KonamiCar'
import ThemeToggle from '../components/ThemeToggle'
import '../layout.css'
import '../styles/MainLayout.css'
import '../styles/Responsive.css'

export default function MainLayout({ children }) {
  const [menuOpen, setMenuOpen] = useState(false)

  // Sidomenyn på dator/padda kan fällas in. Valet sparas mellan besök.
  const [navCollapsed, setNavCollapsed] = useState(
    () => localStorage.getItem('navCollapsed') === 'true',
  )

  const toggleNavCollapsed = () => {
    const next = !navCollapsed
    localStorage.setItem('navCollapsed', String(next))
    setNavCollapsed(next)
  }

  // Stäng mobilmenyn när man klickar på en länk
  const handleNavClick = (e) => {
    if (e.target.closest('a')) setMenuOpen(false)
  }

  return (
    <div className={`layout-container${navCollapsed ? ' nav-collapsed' : ''}`}>
      <header className="layout-header header-fade">
        <img src="/KoncernLogga.png" alt="Wigell logga" />
        <h1>WigellRentals</h1>
        <ThemeToggle />
        <button
          className="menu-toggle"
          aria-label="Meny"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen((open) => !open)}
        >
          {/* Tre streck som morfar till ett kryss */}
          <span className="menu-toggle-bars" aria-hidden="true">
            <span />
            <span />
            <span />
          </span>
        </button>
      </header>

      <aside
        id="sidomeny"
        className={`layout-nav${menuOpen ? ' open' : ''}`}
        onClick={handleNavClick}
      >
        <button
          type="button"
          className="nav-collapse-btn"
          aria-controls="sidomeny"
          aria-expanded={!navCollapsed}
          aria-label={navCollapsed ? 'Fäll ut menyn' : 'Fäll in menyn'}
          title={navCollapsed ? 'Fäll ut menyn' : 'Fäll in menyn'}
          onClick={toggleNavCollapsed}
        >
          <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
            <path
              d="M15 6l-6 6 6 6"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          </svg>
        </button>
        <Navigation />
      </aside>

      <main className="layout-content page-anim">{children}</main>

      <KonamiCar />

      <aside className="layout-promo promo-fade">
        <Promos />
      </aside>
    </div>
  )
}
