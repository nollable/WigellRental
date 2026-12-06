import { useEffect, useState } from 'react'
import '../styles/KonamiCar.css'

const SEQUENCE = [
  'ArrowUp',
  'ArrowUp',
  'ArrowDown',
  'ArrowDown',
  'ArrowLeft',
  'ArrowRight',
  'ArrowLeft',
  'ArrowRight',
  'b',
  'a',
]

// Easter egg: Konami-koden skickar en bil över skärmen
export default function KonamiCar() {
  const [cars, setCars] = useState([])

  useEffect(() => {
    let pos = 0
    const onKey = (e) => {
      const tag = e.target.tagName
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return

      const key = e.key.length === 1 ? e.key.toLowerCase() : e.key
      if (key === SEQUENCE[pos]) {
        pos++
        if (pos === SEQUENCE.length) {
          pos = 0
          setCars((c) => [...c, Date.now()])
        }
      } else {
        pos = key === SEQUENCE[0] ? 1 : 0
      }
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [])

  return cars.map((id) => (
    <span
      key={id}
      className="konami-car"
      aria-hidden="true"
      onAnimationEnd={() => setCars((c) => c.filter((x) => x !== id))}
    >
      🚗
    </span>
  ))
}
