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

  // Stäng mobilmenyn när man klickar på en länk
  const handleNavClick = (e) => {
    if (e.target.closest('a')) setMenuOpen(false)
  }

  return (
    <div className="layout-container">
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
        className={`layout-nav${menuOpen ? ' open' : ''}`}
        onClick={handleNavClick}
      >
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
