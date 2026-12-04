import { useEffect, useId } from 'react'

// Gemensam modal med formulär: rubrik, fält (children) och knappar.
// Stilarna ligger i styles/ui.css.
export default function Modal({
  title,
  subtitle,
  onClose,
  onSubmit,
  submitLabel = 'Spara',
  cancelLabel = 'Avbryt',
  children,
}) {
  const titleId = useId()

  // Escape stänger modalen
  useEffect(() => {
    const onKey = e => {
      if (e.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [onClose])

  function handleSubmit(e) {
    // Alltid först, så att sidan aldrig laddas om av formuläret
    e.preventDefault()
    onSubmit(e)
  }

  return (
    <div className="modal-overlay">
      <div
        className="modal-panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby={titleId}
      >
        <form onSubmit={handleSubmit}>
          <div className="modal-header">
            <h2 id={titleId}>{title}</h2>
            {subtitle && <p>{subtitle}</p>}
          </div>

          <div className="modal-body">{children}</div>

          <div className="modal-actions">
            <button type="button" className="btn btn-ghost" onClick={onClose}>
              {cancelLabel}
            </button>
            <button type="submit" className="btn btn-primary">
              {submitLabel}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

// Etikett + inmatningsfält, kopplade med id
export function Field({ label, ...inputProps }) {
  const id = useId()
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input id={id} {...inputProps} />
    </div>
  )
}
