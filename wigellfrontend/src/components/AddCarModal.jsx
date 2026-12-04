import { useState } from 'react'
import Modal, { Field } from './Modal'

export default function AddCarModal({ onClose, onAdded }) {
  const [form, setForm] = useState({
    name: '',
    model: '',
    feature1: '',
    feature2: '',
    feature3: '',
    type: '',
    price: '',
  })
  const [file, setFile] = useState(null)

  const auth = localStorage.getItem('auth')

  function handleChange(e) {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()

    const formData = new FormData()
    formData.append('name', form.name)
    formData.append('model', form.model)
    formData.append('feature1', form.feature1)
    formData.append('feature2', form.feature2)
    formData.append('feature3', form.feature3)
    formData.append('type', form.type)
    formData.append('price', form.price)
    formData.append('booked', 'false') // ny bil = inte bokad

    if (file) {
      // VIKTIGT: nyckeln måste heta "image" (som i @RequestParam("image"))
      formData.append('image', file)
    }

    const res = await fetch('/api/v1/cars', {
      method: 'POST',
      headers: {
        Authorization: 'Basic ' + auth, // INGEN Content-Type här
      },
      body: formData,
    })

    if (!res.ok) {
      const txt = await res.text().catch(() => '')
      console.error('Add car failed:', res.status, txt)
      alert('Kunde inte skapa bil (' + res.status + ')')
      return
    }

    await onAdded()
    onClose()
  }

  return (
    <Modal
      title="Lägg till bil"
      onClose={onClose}
      onSubmit={handleSubmit}
      submitLabel="Lägg till"
    >
      <div className="field-row">
        <Field
          label="Namn"
          name="name"
          value={form.name}
          onChange={handleChange}
        />
        <Field
          label="Modell"
          name="model"
          value={form.model}
          onChange={handleChange}
        />
      </div>
      <div className="field-row">
        <Field
          label="Typ"
          name="type"
          value={form.type}
          onChange={handleChange}
        />
        <Field
          label="Pris per dag (kr)"
          name="price"
          type="number"
          value={form.price}
          onChange={handleChange}
        />
      </div>
      <Field
        label="Egenskap 1"
        name="feature1"
        value={form.feature1}
        onChange={handleChange}
      />
      <Field
        label="Egenskap 2"
        name="feature2"
        value={form.feature2}
        onChange={handleChange}
      />
      <Field
        label="Egenskap 3"
        name="feature3"
        value={form.feature3}
        onChange={handleChange}
      />
      <Field
        label="Bild (valfritt)"
        type="file"
        accept="image/*"
        onChange={e => setFile(e.target.files[0])}
      />
    </Modal>
  )
}
