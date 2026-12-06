import { useState, useEffect, useRef } from 'react'
import { createPortal } from 'react-dom'
import '../styles/Promos.css'

// Tre olika set med erbjudanden. Kort med "action" är klickbara.
const promos1 = [
  {
    title: 'Hyra bil i 5 dagar?',
    text: 'Betala bara för 7! Mycket bro pris, kompis!',
  },
  {
    title: 'WigellKörven™',
    text: 'Få en WigellKörv när du hämtar bilen. Max 47 per kund.',
    action: 'korv',
    hint: 'Klicka för din kupong 🌭',
  },
  {
    title: 'Wigell Trygg Premium Ultra™',
    text: 'Lägg till trygghetsförsäkring från 9999 kr/dygn. Helt rimligt.',
  },
]

const promos2 = [
  {
    title: 'Nya elbilar!',
    text: 'WigellPower™ Fleet, mer ström än elnätet i Sundsvall.',
  },
  {
    title: 'Wigell Klimatbonus™',
    text: 'För varje mil du kör donerar vi en tanke.',
  },
  {
    title: 'Miljösmart hyrning',
    text: 'Hyr en bil när du egentligen borde cykla.',
  },
]

const promos3 = [
  {
    title: 'VIP-kund',
    text: 'Hoppa före kön. Ja, även framför personalen.',
  },
  {
    title: 'WigellPoints™',
    text: 'Samla poäng. Lös in mot… mer poäng. Fantastiskt värde.',
    action: 'points',
    hint: 'Klicka för att samla poäng',
  },
  {
    title: 'Klimatkompensering?',
    text: 'Vi skickar en GIF på ett träd till din mail.',
  },
]

const sets = [promos1, promos2, promos3]

const COUPON = 'KORV-47-GRATIS'
const POINTS_KEY = 'wigellPoints'

function randomCode() {
  return `${COUPON}-${Math.floor(1000 + Math.random() * 9000)}`
}

export default function Promos() {
  const [indexes, setIndexes] = useState([0, 0, 0])
  const [visible, setVisible] = useState([true, true, true])
  const paused = useRef([false, false, false])

  const [couponCode, setCouponCode] = useState(null)
  const [copied, setCopied] = useState(false)

  const [points, setPoints] = useState(
    () => Number(localStorage.getItem(POINTS_KEY)) || 0,
  )
  const [shownPoints, setShownPoints] = useState(points)
  const shownRef = useRef(points)

  // Rotation – pausas medan man håller musen över ett kort
  useEffect(() => {
    const timers = sets.map((set, col) =>
      setInterval(() => {
        if (paused.current[col]) return
        setVisible((v) => v.map((x, i) => (i === col ? false : x)))
        setTimeout(() => {
          setIndexes((idx) =>
            idx.map((x, i) => (i === col ? (x + 1) % set.length : x)),
          )
          setVisible((v) => v.map((x, i) => (i === col ? true : x)))
        }, 300)
      }, 5000),
    )
    return () => timers.forEach(clearInterval)
  }, [])

  // Räkna upp det visade saldot mot det riktiga
  useEffect(() => {
    localStorage.setItem(POINTS_KEY, String(points))
    let frame
    const tick = () => {
      const shown = shownRef.current
      if (shown >= points) return
      const next = Math.min(points, shown + Math.ceil((points - shown) / 12))
      shownRef.current = next
      setShownPoints(next)
      frame = requestAnimationFrame(tick)
    }
    frame = requestAnimationFrame(tick)
    return () => cancelAnimationFrame(frame)
  }, [points])

  // Stäng kupongen med Escape
  useEffect(() => {
    if (!couponCode) return
    const onKey = (e) => e.key === 'Escape' && setCouponCode(null)
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [couponCode])

  const runAction = (action) => {
    if (action === 'korv') {
      setCopied(false)
      setCouponCode(randomCode())
    } else if (action === 'points') {
      setPoints((p) => p + 50 + Math.floor(Math.random() * 450))
    }
  }

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(couponCode)
      setCopied(true)
    } catch {
      setCopied(false)
    }
  }

  return (
    <div className="promo-box">
      {sets.map((set, col) => {
        const item = set[indexes[col]]
        const clickable = Boolean(item.action)
        return (
          <div
            key={col}
            className={`promo-card ${visible[col] ? 'fade-in' : 'fade-out'}${
              clickable ? ' promo-clickable' : ''
            }`}
            onMouseEnter={() => (paused.current[col] = true)}
            onMouseLeave={() => (paused.current[col] = false)}
            {...(clickable && {
              role: 'button',
              tabIndex: 0,
              onClick: () => runAction(item.action),
              onKeyDown: (e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault()
                  runAction(item.action)
                }
              },
            })}
          >
            <h4>{item.title}</h4>
            <p>{item.text}</p>
            {item.action === 'points' && (
              <p className="promo-points">
                Saldo: {shownPoints.toLocaleString('sv-SE')} p
                <span>Värde: 0,00 kr</span>
              </p>
            )}
            {clickable && <small className="promo-hint">{item.hint}</small>}
          </div>
        )
      })}

      {couponCode &&
        createPortal(
          <div
            className="promo-overlay"
            onClick={() => setCouponCode(null)}
          >
            <div
              className="promo-dialog"
              role="dialog"
              aria-modal="true"
              aria-labelledby="korv-title"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="promo-dialog-emoji">🌭</div>
              <h2 id="korv-title">Grattis! Du har vunnit en WigellKörv™</h2>
              <p>Visa koden vid disken när du hämtar bilen:</p>
              <code className="promo-code">{couponCode}</code>
              <button onClick={copyCode}>
                {copied ? 'Kopierad! ✔' : 'Kopiera kod'}
              </button>
              <p className="promo-fineprint">
                Gäller en (1) WigellKörv per kupong, max 47 kuponger per kund.
                Senap ingår ej. Ketchup ingår ej heller, men vi dömer ingen.
                Kan ej kombineras med WigellPoints™, sunt förnuft eller
                vegetarisk kost.
              </p>
              <button
                className="promo-close"
                onClick={() => setCouponCode(null)}
              >
                Stäng
              </button>
            </div>
          </div>,
          document.body,
        )}
    </div>
  )
}
