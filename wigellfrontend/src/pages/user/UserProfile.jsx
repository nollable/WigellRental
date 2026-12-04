import { useState, useEffect } from 'react'
import EditUserModal from '../../components/EditUserModal'
import '../../styles/Profile.css'

export default function UserProfile() {
  const auth = localStorage.getItem('auth')
  const storedUser = JSON.parse(localStorage.getItem('user')) // innehåller id
  const [currentUser, setCurrentUser] = useState(null)
  const [isEditing, setIsEditing] = useState(false)

  useEffect(() => {
    async function fetchUser() {
      const res = await fetch(
        `/api/v1/users/${storedUser.id}`,
        {
          headers: { Authorization: 'Basic ' + auth },
        }
      )

      if (res.ok) {
        const data = await res.json()
        setCurrentUser(data)

        // Uppdatera localStorage så profilen alltid är aktuell
        localStorage.setItem('user', JSON.stringify(data))
      }
    }

    fetchUser()
  }, [auth, storedUser.id])

  if (!currentUser) {
    return (
      <div className="profile-card" aria-hidden="true">
        <span className="skeleton" style={{ height: 220 }} />
      </div>
    )
  }

  const initials =
    `${currentUser.firstName?.[0] ?? ''}${currentUser.lastName?.[0] ?? ''}`.toUpperCase() ||
    currentUser.username.charAt(0).toUpperCase()

  return (
    <div className="page-fade">
      <header className="page-header">
        <div>
          <p className="eyebrow">Mitt konto</p>
          <h1>Min profil</h1>
          <p className="page-subtitle">
            Det här vet vi om dig. Inget mer, vi lovar.
          </p>
        </div>
      </header>

      <div className="profile-card">
        <div className="profile-head">
          <span className="avatar profile-avatar" aria-hidden="true">
            {initials}
          </span>
          <div className="profile-name">
            <h2>
              {currentUser.firstName} {currentUser.lastName}
            </h2>
            <p>@{currentUser.username}</p>
          </div>
          <button
            className="btn btn-ghost btn-sm"
            onClick={() => setIsEditing(true)}
          >
            Redigera profil
          </button>
        </div>

        <dl className="profile-details">
          <div>
            <dt>E-post</dt>
            <dd>{currentUser.email}</dd>
          </div>
          <div>
            <dt>Telefon</dt>
            <dd>{currentUser.phone}</dd>
          </div>
          <div>
            <dt>Användarnamn</dt>
            <dd>{currentUser.username}</dd>
          </div>
          <div>
            <dt>Bokningar hittills</dt>
            <dd>{currentUser.noOfOrders ?? 0}</dd>
          </div>
        </dl>

        {isEditing && (
          <EditUserModal
            user={currentUser}
            onClose={() => setIsEditing(false)}
            onUpdated={() => {
              // Läs om usern efter ändring
              const updated = JSON.parse(localStorage.getItem('user'))
              setCurrentUser(updated)
            }}
            isAdmin={false}
          />
        )}
      </div>
    </div>
  )
}
