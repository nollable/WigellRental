import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getErrorMessage } from '../utils/apiError'
import { Field } from '../components/Modal'
import { UserIcon } from '../components/Icons'
import '../styles/Auth.css'

export default function Register() {
  const navigate = useNavigate()

  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    username: '',
    phone: '',
    email: '',
    password: '',
  })

  function handleChange(e) {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()

    const res = await fetch('/api/v1/users', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(form),
    })

    if (res.ok) {
      alert('Konto skapat!')
      navigate('/')
    } else {
      // T.ex. "Användarnamnet är upptaget." eller valideringsfel från backenden
      alert(await getErrorMessage(res, 'Kunde inte skapa konto.'))
    }
  }

  return (
    <div className="page-fade auth-page">
      <div className="auth-card auth-card-wide">
        <div className="auth-head">
          <span className="auth-mark" aria-hidden="true">
            <UserIcon size={26} />
          </span>
          <h1>Skapa konto</h1>
          <p>Tar en minut. Ungefär lika lång tid som att hitta bilnycklarna.</p>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="field-row">
            <Field
              label="Förnamn"
              name="firstName"
              value={form.firstName}
              onChange={handleChange}
              autoComplete="given-name"
              required
            />
            <Field
              label="Efternamn"
              name="lastName"
              value={form.lastName}
              onChange={handleChange}
              autoComplete="family-name"
              required
            />
          </div>

          <Field
            label="Användarnamn"
            name="username"
            value={form.username}
            onChange={handleChange}
            autoComplete="username"
            required
          />

          <div className="field-row">
            <Field
              label="E-post"
              name="email"
              type="email"
              value={form.email}
              onChange={handleChange}
              autoComplete="email"
              required
            />
            <Field
              label="Telefon"
              name="phone"
              type="tel"
              value={form.phone}
              onChange={handleChange}
              autoComplete="tel"
              required
            />
          </div>

          <Field
            label="Lösenord (minst 8 tecken)"
            name="password"
            type="password"
            value={form.password}
            onChange={handleChange}
            autoComplete="new-password"
            minLength={8}
            required
          />

          <button type="submit" className="btn btn-primary btn-block">
            Skapa konto
          </button>
        </form>

        <p className="auth-footer">
          Har du redan ett konto? <Link to="/login">Logga in</Link>
        </p>
      </div>
    </div>
  )
}
