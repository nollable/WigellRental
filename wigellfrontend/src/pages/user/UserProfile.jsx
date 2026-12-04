import { useState, useEffect } from 'react'
import EditUserModal from '../../components/EditUserModal'
import '../../styles/Profile.css'

// Hämtar profilen från backenden och sparar den i localStorage.
// Det sparade objektet kommer från inloggningen och har isAdmin, som
// /users/{id} inte skickar. Därför slås de ihop i stället för att skrivas över,
// annars försvinner adminmenyn när en admin öppnar sin profil.
async function fetchProfile(id, auth) {
  const res = await fetch(`/api/v1/users/${id}`, {
    headers: { Authorization: 'Basic ' + auth },
  })
  if (!res.ok) return null

  const data = await res.json()
  const stored = JSON.parse(localStorage.getItem('user')) ?? {}
  localStorage.setItem('user', JSON.stringify({ ...stored, ...data }))
  return data
}

export default function UserProfile() {
  const auth = localStorage.getItem('auth')
  const storedUser = JSON.parse(localStorage.getItem('user')) // innehåller id
  const [currentUser, setCurrentUser] = useState(null)
  const [isEditing, setIsEditing] = useState(false)

  useEffect(() => {
    fetchProfile(storedUser.id, auth).then(data => {
      if (data) setCurrentUser(data)
    })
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
            onUpdated={async () => {
              // Hämta profilen på nytt från backenden efter ändringen
              const updated = await fetchProfile(currentUser.id, auth)
              if (updated) setCurrentUser(updated)
            }}
            isAdmin={false}
          />
        )}
      </div>
    </div>
  )
}
