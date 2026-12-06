import { useState } from 'react'
import { getErrorMessage } from '../utils/apiError'
import Modal, { Field } from './Modal'

export default function AddUserModal({ onClose, onAdded }) {
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    username: '',
    phone: '',
    email: '',
    password: '',
    role: 'ROLE_USER',
  })

  const auth = localStorage.getItem('auth')

  function handleChange(e) {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()

    const body = {
      firstName: form.firstName,
      lastName: form.lastName,
      username: form.username,
      phone: form.phone,
      email: form.email,
      password: form.password,
      role: form.role,
    }

    const res = await fetch('/api/v1/users', {
      method: 'POST',
      headers: {
        Authorization: 'Basic ' + auth,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(body),
    })

    if (res.ok) {
      await onAdded()
      onClose()
    } else {
      alert(await getErrorMessage(res, 'Kunde inte skapa användaren.'))
    }
  }

  return (
    <Modal
      title="Lägg till användare"
      onClose={onClose}
      onSubmit={handleSubmit}
      submitLabel="Lägg till"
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
          type="email"
          value={form.email}
          onChange={handleChange}
        />
      </div>
      <Field
        label="Lösenord"
        name="password"
        type="password"
        value={form.password}
        onChange={handleChange}
      />
    </Modal>
  )
}
