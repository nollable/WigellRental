import { useEffect, useRef, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import {
  CalendarPlusIcon,
  ChevronDownIcon,
  ClipboardIcon,
  LogoutIcon,
  UserIcon,
} from './Icons'
import '../styles/AccountMenu.css'

function logout() {
  localStorage.removeItem('auth')
  localStorage.removeItem('user')
  window.location.href = '/'
}

// Inloggning/konto uppe till höger i headern.
// useLocation gör att komponenten ritas om vid sidbyte, så att den
// märker när någon precis loggat in (inloggningen ligger i localStorage).
export default function AccountMenu() {
  useLocation()
  const [open, setOpen] = useState(false)
  const ref = useRef(null)
  const close = () => setOpen(false)

  const auth = localStorage.getItem('auth')
  const user = localStorage.getItem('user')
    ? JSON.parse(localStorage.getItem('user'))
    : null

  // Stäng vid klick utanför eller Escape
  useEffect(() => {
    if (!open) return
    const onPointer = e => {
      if (!ref.current?.contains(e.target)) setOpen(false)
    }
    const onKey = e => {
      if (e.key === 'Escape') setOpen(false)
    }
    document.addEventListener('pointerdown', onPointer)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('pointerdown', onPointer)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  if (!auth) {
    return (
      <div className="account-actions">
        <Link to="/login" className="btn btn-ghost btn-sm">
          Logga in
        </Link>
        <Link to="/register" className="btn btn-primary btn-sm account-register">
          Skapa konto
        </Link>
      </div>
    )
  }

  const username = user?.username ?? 'Konto'
  const initial = username.charAt(0).toUpperCase()

  return (
    <div className="account" ref={ref}>
      <button
        type="button"
        className="account-trigger"
        aria-haspopup="menu"
        aria-expanded={open}
        onClick={() => setOpen(o => !o)}
      >
        <span className="avatar" aria-hidden="true">
          {initial}
        </span>
        <span className="account-name">{username}</span>
        <ChevronDownIcon size={16} className="account-chevron" />
      </button>

      {open && (
        <div className="account-menu" role="menu">
          <div className="account-menu-head">
            <span className="avatar avatar-lg" aria-hidden="true">
              {initial}
            </span>
            <div>
              <p className="account-menu-name">{username}</p>
              <p className="account-menu-role">
                {user?.isAdmin ? 'Administratör' : 'Kund'}
              </p>
            </div>
          </div>
          <Link to="/bookcar" role="menuitem" className="account-menu-item" onClick={close}>
            <CalendarPlusIcon size={18} /> Boka en bil
          </Link>
          <Link to="/bookings" role="menuitem" className="account-menu-item" onClick={close}>
            <ClipboardIcon size={18} /> Mina bokningar
          </Link>
          <Link to="/userprofile" role="menuitem" className="account-menu-item" onClick={close}>
            <UserIcon size={18} /> Min profil
          </Link>
          <hr />
          <button
            type="button"
            role="menuitem"
            className="account-menu-item account-logout"
            onClick={logout}
          >
            <LogoutIcon size={18} /> Logga ut
          </button>
        </div>
      )}
    </div>
  )
}
