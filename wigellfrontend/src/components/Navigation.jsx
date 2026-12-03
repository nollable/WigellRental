import { useLayoutEffect, useRef } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import LoginSection from './LoginSection'

export default function Navigation() {
  const auth = localStorage.getItem('auth')
  const user = localStorage.getItem('user')
    ? JSON.parse(localStorage.getItem('user'))
    : null

  const isLoggedIn = !!auth
  const isAdmin = user?.isAdmin === true

  const { pathname } = useLocation()
  const navRef = useRef(null)
  const indicatorRef = useRef(null)

  // Flytta indikatorn till den aktiva länken. Mäts med getBoundingClientRect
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
    <nav className="nav-container" ref={navRef}>
      <span className="nav-indicator" ref={indicatorRef} aria-hidden="true" />
      <ul>
        <li>
          <NavLink to="/" end>Hem</NavLink>
        </li>

        <li>
          <NavLink to="/cars">Våra bilar</NavLink>
        </li>

        <li>
          <NavLink to="/under-huven">Under huven</NavLink>
        </li>

        {isLoggedIn && (
          <>
            <li>
              <NavLink to="/bookings">Bokningar</NavLink>
            </li>
            <li>
              <NavLink to="/bookcar">Boka en bil</NavLink>
            </li>
            <li>
              <NavLink to="/userprofile">Min Profil</NavLink>
            </li>
          </>
        )}

        {isAdmin && (
          <>
            <li>
              <NavLink to="/admin/users">Admin – Användare</NavLink>
            </li>
            <li>
              <NavLink to="/admin/cars">Admin – Bilar</NavLink>
            </li>
            <li>
              <NavLink to="/admin/bookings">Admin – Bokningar</NavLink>
            </li>
          </>
        )}
      </ul>

      <LoginSection />
    </nav>
  )
}
