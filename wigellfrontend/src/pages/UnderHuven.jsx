import '../styles/UnderHuven.css'

const requestFlow = [
  {
    icon: '🧑‍💻',
    title: 'Besökare',
    text: 'Webbläsare på dator, surfplatta eller mobil.',
  },
  {
    icon: '☁️',
    title: 'Cloudflare Tunnel',
    text: 'HTTPS utåt. Inga öppna portar i routern – Pi:n ringer ut till Cloudflare.',
  },
  {
    icon: '🌐',
    title: 'nginx',
    text: 'Serverar den byggda React/Vite-appen och proxar /api vidare till backend.',
    onPi: true,
  },
  {
    icon: '☕',
    title: 'Spring Boot',
    text: 'REST-API med affärslogik, inloggning och bokningar.',
    onPi: true,
  },
  {
    icon: '🐬',
    title: 'MySQL 8',
    text: 'Bilar, användare och bokningar. Data i en Docker-volym.',
    onPi: true,
  },
]

const deployFlow = [
  { icon: '📝', title: 'git push', text: 'Kod pushas till main på GitHub.' },
  {
    icon: '⚙️',
    title: 'GitHub Actions',
    text: 'CI bygger multi-arch-images (amd64 + arm64) för frontend och backend.',
  },
  {
    icon: '📦',
    title: 'ghcr.io',
    text: 'Färdiga images pushas till GitHub Container Registry.',
  },
  {
    icon: '🐳',
    title: 'Watchtower',
    text: 'CD: bevakar registryt, drar nya images och startar om containrarna.',
  },
]

function Flow({ steps }) {
  return (
    <div className="flow">
      {steps.map((step, i) => (
        <div className="flow-step" key={step.title}>
          {i > 0 && <span className="flow-arrow" aria-hidden="true" />}
          <div className={`flow-node${step.onPi ? ' flow-node-pi' : ''}`}>
            <span className="flow-icon" aria-hidden="true">
              {step.icon}
            </span>
            <strong>{step.title}</strong>
            <p>{step.text}</p>
          </div>
        </div>
      ))}
    </div>
  )
}

export default function UnderHuven() {
  return (
    <div className="page-fade under-huven">
      <h1>Under huven</h1>
      <p className="uh-intro">
        WigellRentals körs inte i något stort moln, utan på en Raspberry Pi
        (ARM64) hemma. Allt startas med Docker Compose – en container var för
        nginx/frontend, Spring Boot och MySQL. Så här hänger det ihop.
      </p>

      <h2>Vägen för ett anrop</h2>
      <p className="uh-legend">
        <span className="uh-legend-swatch" /> = körs i Docker Compose på
        Raspberry Pi:n
      </p>
      <Flow steps={requestFlow} />

      <h2>Från kod till produktion</h2>
      <Flow steps={deployFlow} />

      <h2>Stacken</h2>
      <ul className="uh-stack">
        <li>
          <strong>Frontend:</strong> React 19 + Vite, React Router
        </li>
        <li>
          <strong>Webbserver:</strong> nginx (statiska filer + reverse proxy
          för /api)
        </li>
        <li>
          <strong>Backend:</strong> Spring Boot (Java)
        </li>
        <li>
          <strong>Databas:</strong> MySQL 8
        </li>
        <li>
          <strong>Drift:</strong> Docker Compose på Raspberry Pi (ARM64)
        </li>
        <li>
          <strong>CI/CD:</strong> GitHub Actions → ghcr.io → Watchtower
        </li>
        <li>
          <strong>Exponering:</strong> Cloudflare Tunnel
        </li>
      </ul>
    </div>
  )
}
