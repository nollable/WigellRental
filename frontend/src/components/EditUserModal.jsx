import { useState, useEffect } from 'react'
import Modal, { Field } from './Modal'
import { getErrorMessage } from '../utils/apiError'

export default function EditUserModal({ user, onClose, onUpdated, isAdmin }) {
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    username: '',
    phone: '',
    email: '',
    password: '',
    role: '',
    noOfOrders: 0,
  })

  const auth = localStorage.getItem('auth')

  // Load initial values from selected user
  useEffect(() => {
    if (!user) return

    queueMicrotask(() => {
      setForm({
        firstName: user.firstName || '',
        lastName: user.lastName || '',
        username: user.username || '',
        phone: user.phone || '',
        email: user.email || '',
        password: '',
        role: user.role || 'ROLE_USER',
        noOfOrders: user.noOfOrders ?? 0,
      })
    })
  }, [user])

  function handleChange(e) {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  async function handleSubmit(e) {
    if (!isAdmin && user.id !== JSON.parse(localStorage.getItem('user')).id) {
      alert('Du kan bara ändra ditt eget konto.')
      return
    }
    e.preventDefault()

    const body = {
      firstName: form.firstName,
      lastName: form.lastName,
      username: form.username,
      phone: form.phone,
      email: form.email,
    }
    // Tomt lösenordsfält = ingen ändring, så då skickas inget lösenord alls
    if (form.password !== '') {
      body.password = form.password
    }
    // Bara admin får ändra roll (backend ignorerar den annars)
    if (isAdmin) {
      body.role = form.role
    }

    const res = await fetch(`/api/v1/users/${user.id}`, {
      method: 'PUT',
      headers: {
        Authorization: 'Basic ' + auth,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(body),
    })

    if (res.ok) {
      await onUpdated()
      onClose()
    } else {
      alert(await getErrorMessage(res, 'Kunde inte uppdatera användaren.'))
    }
  }

  return (
    <Modal
      title="Redigera användare"
      subtitle={user.username}
      onClose={onClose}
      onSubmit={handleSubmit}
    >
      <div className="field-row">
        <Field
          label="Förnamn"
          name="firstName"
          value={form.firstName}
          onChange={handleChange}
        />
        <Field
          label="Efternamn"
          name="lastName"
          value={form.lastName}
          onChange={handleChange}
        />
      </div>
      <Field
        label="Användarnamn"
        name="username"
        value={form.username}
        onChange={handleChange}
        disabled={!isAdmin}
      />
      <div className="field-row">
        <Field
          label="Telefon"
          name="phone"
          value={form.phone}
          onChange={handleChange}
        />
        <Field
          label="E-post"
          name="email"
          value={form.email}
          onChange={handleChange}
        />
      </div>
      <Field
        label="Nytt lösenord (frivilligt)"
        name="password"
        type="password"
        value={form.password}
        onChange={handleChange}
      />
    </Modal>
  )
}
