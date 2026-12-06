import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import Navigation from '../components/Navigation'
import Promos from '../components/Promos'
import DevContactCard from '../components/DevContactCard'
import Footer from '../components/Footer'
import KonamiCar from '../components/KonamiCar'
import ThemeToggle from '../components/ThemeToggle'
import Logo from '../components/Logo'
import AccountMenu from '../components/AccountMenu'
import { ChevronLeftIcon } from '../components/Icons'
import '../styles/MainLayout.css'
import '../styles/Responsive.css'

export default function MainLayout({ children }) {
  const [menuOpen, setMenuOpen] = useState(false)

  // På Under huven byts kampanjkorten mot ett kontaktkort
  const { pathname } = useLocation()
  const showContactCard = pathname === '/under-huven'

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
        <Link to="/" className="brand" aria-label="kson rental, till startsidan">
          <Logo className="brand-mark" />
          <span className="brand-name">kson rental</span>
        </Link>

        <div className="header-actions">
          <ThemeToggle />
          <AccountMenu />
          <button
            className="menu-toggle"
            aria-label="Meny"
            aria-controls="sidomeny"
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
        </div>
      </header>

      <aside
        id="sidomeny"
        className={`layout-nav${menuOpen ? ' open' : ''}`}
        onClick={handleNavClick}
      >
        <div className="nav-inner">
          <Navigation collapsed={navCollapsed} />

          <button
            type="button"
            className="nav-collapse-btn"
            aria-controls="sidomeny"
            aria-expanded={!navCollapsed}
            title={navCollapsed ? 'Fäll ut menyn' : undefined}
            onClick={toggleNavCollapsed}
          >
            <ChevronLeftIcon className="nav-icon nav-collapse-icon" />
            <span className="nav-label">
              {navCollapsed ? 'Fäll ut menyn' : 'Fäll in menyn'}
            </span>
          </button>
        </div>
      </aside>

      <main className="layout-content page-anim">
        <div className="layout-page">{children}</div>
        <Footer />
      </main>

      <KonamiCar />

      <aside
        className="layout-promo promo-fade"
        aria-label={showContactCard ? 'Kontakt' : 'Erbjudanden'}
      >
        {showContactCard ? <DevContactCard /> : <Promos />}
      </aside>
    </div>
  )
}
