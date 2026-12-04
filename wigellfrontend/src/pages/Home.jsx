import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import '../styles/Home.css'

const DEMO_USER = 'demo123'
const DEMO_PASSWORD = 'demo123'

const prefersReducedMotion = () =>
  typeof window !== 'undefined' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches

// Enkel bil i profil, används i flottan på tidslinjen
function CarSide({ className = '' }) {
  return (
    <svg
      className={className}
      viewBox="0 0 64 28"
      aria-hidden="true"
      focusable="false"
    >
      <path
        d="M6 19 L10 11 Q12 7 17 7 L38 7 Q43 7 47 11 L52 15 L58 16 Q61 17 61 20 L61 22 L3 22 L3 20 Q3 19 6 19 Z"
        fill="currentColor"
      />
      <path d="M17 10 L25 10 L25 15 L13 15 Z M28 10 L37 10 Q41 10 44 15 L28 15 Z" fill="var(--surface)" opacity="0.85" />
      <circle cx="16" cy="22" r="5" fill="var(--text)" />
      <circle cx="16" cy="22" r="2" fill="var(--surface)" />
      <circle cx="48" cy="22" r="5" fill="var(--text)" />
      <circle cx="48" cy="22" r="2" fill="var(--surface)" />
    </svg>
  )
}

// Bil sedd uppifrån, kör längs vägen när man scrollar
function CarTop() {
  return (
    <svg viewBox="0 0 24 40" aria-hidden="true" focusable="false">
      <rect x="2" y="2" width="20" height="36" rx="7" fill="var(--accent)" />
      <rect x="5" y="9" width="14" height="7" rx="2" fill="var(--surface)" opacity="0.9" />
      <rect x="5" y="27" width="14" height="5" rx="2" fill="var(--surface)" opacity="0.6" />
      <rect x="4" y="3" width="4" height="2" rx="1" fill="#ffe8a3" />
      <rect x="16" y="3" width="4" height="2" rx="1" fill="#ffe8a3" />
    </svg>
  )
}

// Kopierar text till urklipp och visar en kort bekräftelse
function CopyValue({ label, value }) {
  const [copied, setCopied] = useState(false)

  async function copy() {
    try {
      await navigator.clipboard.writeText(value)
      setCopied(true)
      setTimeout(() => setCopied(false), 1600)
    } catch {
      // Urklipp kräver säker kontext; utan det får man markera själv
    }
  }

  return (
    <div className="keycard-row">
      <span className="keycard-label">{label}</span>
      <button
        type="button"
        className={`keycard-value${copied ? ' is-copied' : ''}`}
        onClick={copy}
        title="Klicka för att kopiera"
      >
        <code>{value}</code>
        <span className="keycard-hint" aria-live="polite">
          {copied ? 'Kopierat' : 'Kopiera'}
        </span>
      </button>
    </div>
  )
}

// Räknar upp till target när elementet syns
function CountUp({ target, duration = 1200 }) {
  const ref = useRef(null)
  const [value, setValue] = useState(0)
  const reduced = prefersReducedMotion()

  useEffect(() => {
    if (reduced || target == null || !ref.current) return

    let frame
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (!entry.isIntersecting) return
        observer.disconnect()
        const start = performance.now()
        const tick = now => {
          const t = Math.min((now - start) / duration, 1)
          const eased = 1 - Math.pow(1 - t, 3)
          setValue(Math.round(eased * target))
          if (t < 1) frame = requestAnimationFrame(tick)
        }
        frame = requestAnimationFrame(tick)
      },
      { threshold: 0.6 }
    )
    observer.observe(ref.current)

    return () => {
      observer.disconnect()
      cancelAnimationFrame(frame)
    }
  }, [target, duration, reduced])

  return <span ref={ref}>{reduced ? (target ?? 0) : value}</span>
}

// Tidslinje där en bil kör längs vägen i takt med scrollningen
function Timeline({ children }) {
  const ref = useRef(null)

  useEffect(() => {
    const el = ref.current
    if (!el) return

    // Tona in hållplatserna när de kommer in i bild
    const stops = el.querySelectorAll('.stop')
    let observer
    if (prefersReducedMotion()) {
      stops.forEach(s => s.classList.add('is-visible'))
    } else {
      observer = new IntersectionObserver(
        entries =>
          entries.forEach(entry => {
            if (entry.isIntersecting) {
              entry.target.classList.add('is-visible')
              observer.unobserve(entry.target)
            }
          }),
        { threshold: 0.2 }
      )
      stops.forEach(s => observer.observe(s))
    }

    // Innehållet scrollar i en egen container, så vi lyssnar i capture-fasen
    let frame
    const update = () => {
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => {
        const rect = el.getBoundingClientRect()
        const anchor = window.innerHeight * 0.55
        const progress = Math.min(
          Math.max((anchor - rect.top) / rect.height, 0),
          1
        )
        el.style.setProperty('--progress', progress.toFixed(4))
      })
    }
    update()
    document.addEventListener('scroll', update, { capture: true, passive: true })
    window.addEventListener('resize', update)

    return () => {
      observer?.disconnect()
      cancelAnimationFrame(frame)
      document.removeEventListener('scroll', update, { capture: true })
      window.removeEventListener('resize', update)
    }
  }, [])

  return (
    <div className="timeline" ref={ref}>
      <div className="road" aria-hidden="true">
        <div className="road-car">
          <CarTop />
        </div>
      </div>
      <ol className="stops">{children}</ol>
    </div>
  )
}

function Stop({ when, title, children }) {
  return (
    <li className="stop">
      <span className="stop-marker" aria-hidden="true" />
      <div className="stop-body">
        <span className="stop-when">{when}</span>
        <h3>{title}</h3>
        {children}
      </div>
    </li>
  )
}

export default function Home() {
  const [carCount, setCarCount] = useState(null)

  useEffect(() => {
    fetch('/api/v1/cars')
      .then(res => (res.ok ? res.json() : Promise.reject(res.status)))
      .then(cars => setCarCount(Array.isArray(cars) ? cars.length : null))
      .catch(() => setCarCount(null))
  }, [])

  return (
    <div className="page-fade home">
      {/* HERO + DEMOKONTO */}
      <section className="home-hero">
        <div className="hero-text">
          <p className="hero-eyebrow">Wigell Biluthyrning</p>
          <h1>
            Bilar att hyra.
            <br />
            <span className="hero-accent">Historier på köpet.</span>
          </h1>
          <p className="hero-lead">
            Vi började med en bil som inte startade i minusgrader. Nu har vi
            flera som gör det, ett bokningssystem som oftast fungerar och en
            tydlig policy om baggar.
          </p>
          <div className="hero-actions">
            <Link to="/cars" className="home-btn home-btn-primary">
              Se bilarna
            </Link>
            <Link to="/bookcar" className="home-btn home-btn-ghost">
              Boka en bil
            </Link>
          </div>
        </div>

        <aside className="keycard" aria-label="Demokonto">
          <span className="keycard-hole" aria-hidden="true" />
          <p className="keycard-title">Provkör sajten</p>
          <p className="keycard-text">
            Inget konto? Låna vårt. Logga in uppe till höger med:
          </p>
          <CopyValue label="Användarnamn" value={DEMO_USER} />
          <CopyValue label="Lösenord" value={DEMO_PASSWORD} />
          <p className="keycard-note">
            Var snäll mot bilarna. De har inte bett om det här.
          </p>
        </aside>
      </section>

      {/* TIDSLINJE */}
      <section className="home-section">
        <h2>Hur det gick till</h2>
        <p className="section-lead">En kort och lätt överdriven företagshistorik.</p>

        <Timeline>
          <Stop when="År 0" title="Kaffekoppen">
            <p>
              En sen kväll satt vår grundare och stirrade ner i en kaffekopp,
              som om den hade svaren på livet. Den hade ett.
            </p>
            <blockquote className="speech">
              Tänk om man köper en bil … och hyr ut den?
            </blockquote>
            <p>
              Normala människor hade sovit på saken. Grundaren köpte en
              begagnad kombi samma vecka. Utan pengar, utan plan och utan
              logga. Bilen startade varannan gång, vilket i branschen kallas
              femtio procents tillgänglighet.
            </p>
          </Stop>

          <Stop when="År 1–3" title="Imperiet växer">
            <div className="fleet" aria-label="En bil blev två, två blev fyra">
              <div className="fleet-row">
                <CarSide className="fleet-car" />
              </div>
              <div className="fleet-row">
                <CarSide className="fleet-car" />
                <CarSide className="fleet-car" />
              </div>
              <div className="fleet-row">
                <CarSide className="fleet-car" />
                <CarSide className="fleet-car" />
                <CarSide className="fleet-car" />
                <CarSide className="fleet-car" />
              </div>
            </div>
            <p>
              En bil blev två. Två blev fyra. Fyra blev ett pärmsystem, tre
              Excelfiler som alla hette <code>slutgiltig_v2</code> och en
              parkering som tog slut.
            </p>
            <p>
              Kunderna undrade om de fick ta med hunden, barnen, svärmor och vid
              ett tillfälle en bagge. Svaret är numera nej.
              <sup>*</sup>
            </p>
            <p className="footnote">
              <sup>*</sup> Baggen var för övrigt en utmärkt passagerare. Det
              var principen det handlade om.
            </p>
          </Stop>

          <Stop when="Idag" title="Allt är digitalt. Nästan.">
            <p>
              Bokningarna sker på webben, bilarna bor i en databas och servern
              är en Raspberry Pi som står och surrar i ett hörn. Den har aldrig
              klagat. <Link to="/under-huven">Så funkar det under huven</Link>.
            </p>
            <dl className="faq">
              <dt>Kan bilen köra själv?</dt>
              <dd>Nej. Men den står still väldigt bra.</dd>
              <dt>Får man ta med en bagge?</dt>
              <dd>Se ovan.</dd>
            </dl>
          </Stop>

          <Stop when="Snart" title="Framtiden">
            <p>
              Det här är bara början. Snart dyker det upp mer smart, dynamiskt
              och <s>fantastiskt</s> helt okej innehåll på den här sidan. Vi har
              en vision. Vi har också en kaffekopp till.
            </p>
          </Stop>
        </Timeline>
      </section>

      {/* SIFFROR */}
      <section className="home-section">
        <h2>Wigell i siffror</h2>
        <p className="section-lead">Granskade av ingen. Stämmer ungefär.</p>
        <div className="stats">
          <div className="stat">
            <span className="stat-value">
              {carCount != null ? <CountUp target={carCount} /> : '–'}
            </span>
            <span className="stat-label">bilar i flottan just nu</span>
          </div>
          <div className="stat">
            <span className="stat-value">
              <CountUp target={1} />
            </span>
            <span className="stat-label">bagge, historiskt sett</span>
          </div>
          <div className="stat">
            <span className="stat-value">∞</span>
            <span className="stat-label">frågor om bilen kan köra själv</span>
          </div>
          <div className="stat">
            <span className="stat-value">
              <CountUp target={97} />
              <small>%</small>
            </span>
            <span className="stat-label">upptid, för det mesta</span>
          </div>
        </div>
      </section>

      {/* STÄMPEL */}
      <div className="stamp-wrap">
        <div className="stamp">
          <span className="stamp-top">Började med en bil</span>
          <span className="stamp-main">Nu ett imperium</span>
          <span className="stamp-bottom">… typ</span>
        </div>
      </div>
    </div>
  )
}
