import { useState } from 'react'
import Modal, { Field } from './Modal'

export default function EditBookingModal({ booking, onClose, onSave }) {
  const [form, setForm] = useState({
    fromDate: booking.fromDate,
    toDate: booking.toDate,
    userId: booking.userId,
    carId: booking.carId,
    active: booking.active,
  })

  function handleChange(e) {
    const { name, value, type, checked } = e.target
    setForm(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  function handleSubmit() {
    onSave({
      ...booking,
      ...form,
    })
  }

  return (
    <Modal
      title={`Ändra bokning #${booking.id}`}
      onClose={onClose}
      onSubmit={handleSubmit}
    >
      <div className="field-row">
        <Field
          label="Från"
          type="date"
          name="fromDate"
          value={form.fromDate}
          onChange={handleChange}
        />
        <Field
          label="Till"
          type="date"
          name="toDate"
          value={form.toDate}
          onChange={handleChange}
        />
      </div>
      <div className="field-row">
        <Field
          label="Användar-id"
          type="number"
          name="userId"
          value={form.userId}
          onChange={handleChange}
        />
        <Field
          label="Bil-id"
          type="number"
          name="carId"
          value={form.carId}
          onChange={handleChange}
        />
      </div>
      <label className="field-check">
        <input
          type="checkbox"
          name="active"
          checked={form.active}
          onChange={handleChange}
        />
        Aktiv bokning
      </label>
    </Modal>
  )
}
