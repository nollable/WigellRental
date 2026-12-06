import { useLayoutEffect, useRef } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import {
  CalendarPlusIcon,
  CarIcon,
  ClipboardIcon,
  HomeIcon,
  KeyIcon,
  UserIcon,
  UsersIcon,
  GaugeIcon,
} from './Icons'

const PUBLIC_LINKS = [
  { to: '/', label: 'Hem', icon: HomeIcon, end: true },
  { to: '/cars', label: 'Våra bilar', icon: CarIcon },
  { to: '/under-huven', label: 'Under huven', icon: GaugeIcon },
]

const USER_LINKS = [
  { to: '/bookcar', label: 'Boka en bil', icon: CalendarPlusIcon },
  { to: '/bookings', label: 'Mina bokningar', icon: ClipboardIcon },
  { to: '/userprofile', label: 'Min profil', icon: UserIcon },
]

const ADMIN_LINKS = [
  { to: '/admin/users', label: 'Användare', icon: UsersIcon },
  { to: '/admin/cars', label: 'Bilar', icon: KeyIcon },
  { to: '/admin/bookings', label: 'Bokningar', icon: ClipboardIcon },
]

function NavGroup({ title, links, collapsed }) {
  return (
    <div className="nav-group">
      {title && <p className="nav-group-title">{title}</p>}
      <ul>
        {links.map(link => {
          const Icon = link.icon
          return (
            <li key={link.to}>
              <NavLink
                to={link.to}
                end={link.end}
                className="nav-link"
                // Tooltip när menyn är infälld och bara ikonerna syns
                title={collapsed ? link.label : undefined}
              >
                <Icon className="nav-icon" />
                <span className="nav-label">{link.label}</span>
              </NavLink>
            </li>
          )
        })}
      </ul>
    </div>
  )
}

export default function Navigation({ collapsed = false }) {
  const auth = localStorage.getItem('auth')
  const user = localStorage.getItem('user')
    ? JSON.parse(localStorage.getItem('user'))
    : null

  const isLoggedIn = !!auth
  const isAdmin = user?.isAdmin === true

  const { pathname } = useLocation()
  const navRef = useRef(null)
  const indicatorRef = useRef(null)

  // Flytta markeringen till den aktiva länken. Mäts med getBoundingClientRect
  // i stället för offsetTop: ett <li> mitt i sin inslide-animation blir
  // tillfälligt offsetParent i Chrome och ger då fel värde. Animationerna
  // flyttar bara i sidled, så Y-led blir rätt ändå.
  useLayoutEffect(() => {
    const nav = navRef.current
    const indicator = indicatorRef.current

    const place = () => {
      const active = nav.querySelector('a.active')
      if (!active) {
        indicator.style.opacity = '0'
        return
      }
      const linkBox = active.getBoundingClientRect()
      const top = linkBox.top - nav.getBoundingClientRect().top
      indicator.style.opacity = '1'
      indicator.style.height = `${linkBox.height}px`
      indicator.style.transform = `translateY(${top}px)`

      // Första placeringen ska inte glida in från toppen
      if (!indicator.dataset.ready) {
        requestAnimationFrame(() => (indicator.dataset.ready = 'true'))
      }
    }

    place()
    // Mät om när listan ändrar storlek (typsnitt laddas, skärmen roteras m.m.)
    const observer = new ResizeObserver(place)
    observer.observe(nav)
    return () => observer.disconnect()
  }, [pathname, isLoggedIn, isAdmin])

  return (
    <nav className="nav-container" ref={navRef} aria-label="Huvudmeny">
      <span className="nav-indicator" ref={indicatorRef} aria-hidden="true" />

      <NavGroup links={PUBLIC_LINKS} collapsed={collapsed} />

      {isLoggedIn && (
        <NavGroup title="Mitt konto" links={USER_LINKS} collapsed={collapsed} />
      )}

      {isAdmin && (
        <NavGroup title="Admin" links={ADMIN_LINKS} collapsed={collapsed} />
      )}
    </nav>
  )
}
