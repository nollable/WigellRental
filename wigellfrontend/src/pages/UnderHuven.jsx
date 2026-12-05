import {
  ArrowDown,
  ArrowRight,
  Cloud,
  Coffee,
  Database,
  GitCommitHorizontal,
  Globe,
  Monitor,
  Package,
  RefreshCw,
  Workflow,
} from 'lucide-react'
import DevAvatar from '../components/DevAvatar'
import OpenToWorkPill from '../components/OpenToWorkPill'
import { devProfile, devLinks, externalLinkProps } from '../data/devProfile'
import '../styles/UnderHuven.css'

const requestFlow = [
  {
    icon: Monitor,
    title: 'Besökare',
    text: 'Webbläsare på dator, surfplatta eller mobil.',
  },
  {
    icon: Cloud,
    title: 'Cloudflare Tunnel',
    text: 'HTTPS utåt. Inga öppna portar i routern – Pi:n ringer ut till Cloudflare.',
  },
  {
    icon: Globe,
    title: 'nginx',
    text: 'Serverar den byggda React/Vite-appen och proxar /api vidare till backend.',
    onPi: true,
  },
  {
    icon: Coffee,
    title: 'Spring Boot',
    text: 'REST-API med affärslogik, inloggning och bokningar.',
    onPi: true,
  },
  {
    icon: Database,
    title: 'MySQL 8',
    text: 'Bilar, användare och bokningar. Data i en Docker-volym.',
    onPi: true,
  },
]

// href är valfritt: finns det renderas noden som en länk
const deployFlow = [
  {
    icon: GitCommitHorizontal,
    title: 'git push',
    text: 'Kod pushas till main på GitHub.',
    href: 'https://github.com/nollable/WigellRental',
  },
  {
    icon: Workflow,
    title: 'GitHub Actions',
    text: 'CI bygger multi-arch-images (amd64 + arm64) för frontend och backend.',
    href: 'https://github.com/nollable/WigellRental/actions',
  },
  {
    icon: Package,
    title: 'ghcr.io',
    text: 'Färdiga images pushas till GitHub Container Registry.',
    href: 'https://github.com/nollable?tab=packages&repo_name=WigellRental',
  },
  {
    icon: RefreshCw,
    title: 'Watchtower',
    text: 'CD: bevakar registryt, drar nya images och startar om containrarna.',
  },
]

// Grupperna under "Stacken". Versionerna följer package.json och pom.xml.
const stack = [
  { label: 'Frontend', items: ['React 19', 'Vite 7', 'React Router 7'] },
  { label: 'Webbserver', items: ['nginx'] },
  { label: 'Backend', items: ['Java 21', 'Spring Boot 3.4'] },
  { label: 'Databas', items: ['MySQL 8'] },
  { label: 'Drift', items: ['Docker Compose', 'Raspberry Pi 5 (ARM64)'] },
  { label: 'CI/CD', items: ['GitHub Actions', 'ghcr.io', 'Watchtower'] },
  { label: 'Exponering', items: ['Cloudflare Tunnel'] },
]

// Samma storlek och linjetjocklek som menyns ikoner (Icons.jsx)
const iconProps = { size: 20, strokeWidth: 1.8, 'aria-hidden': true }

// Pilarna mellan stegen är större och tjockare så att de syns tydligt
const arrowProps = { size: 26, strokeWidth: 2.4 }

// Länkarna i "Vem har byggt det här?". Lägg till fler i devLinks (data/devProfile.js).
const aboutLinks = [devLinks.repo, devLinks.github, devLinks.linkedin]

function Flow({ steps }) {
  return (
    <div className="flow">
      {steps.map((step, i) => {
        const className = `flow-node${step.onPi ? ' flow-node-pi' : ''}`
        const StepIcon = step.icon
        const content = (
          <>
            <span className="flow-icon">
              <StepIcon {...iconProps} />
            </span>
            <strong>{step.title}</strong>
            <p>{step.text}</p>
          </>
        )

        return (
          <div className="flow-step" key={step.title}>
            {/* Båda pilarna renderas, CSS visar rätt en vid 1024px */}
            {i > 0 && (
              <span className="flow-arrow" aria-hidden="true">
                <ArrowRight className="flow-arrow-right" {...arrowProps} />
                <ArrowDown className="flow-arrow-down" {...arrowProps} />
              </span>
            )}
            {step.href ? (
              <a
                className={`${className} flow-node-link`}
                href={step.href}
                {...externalLinkProps}
              >
                {content}
              </a>
            ) : (
              <div className={className}>{content}</div>
            )}
          </div>
        )
      })}
    </div>
  )
}

export default function UnderHuven() {
  return (
    <div className="page-fade under-huven">
      <h1>Under huven</h1>

      <section className="uh-hero" aria-label="Om utvecklaren">
        <DevAvatar />
        <div className="uh-hero-text">
          <div className="uh-hero-head">
            <strong className="uh-hero-name">{devProfile.name}</strong>
            <OpenToWorkPill />
          </div>
          <p className="uh-hero-title">{devProfile.fullTitle}</p>
          <p className="uh-hero-cta">{devProfile.cta}</p>
        </div>
        <div className="uh-hero-actions">
          <a
            className="btn btn-primary"
            href={devLinks.linkedin.href}
            {...externalLinkProps}
          >
            {devLinks.linkedin.label}
          </a>
          <a
            className="btn btn-ghost"
            href={devLinks.github.href}
            {...externalLinkProps}
          >
            {devLinks.github.label}
          </a>
        </div>
      </section>

      <p className="uh-intro">
        WigellRentals körs inte i något stort moln, utan på en Raspberry Pi
        (ARM64) hemma. Allt startas med Docker Compose, en container var för
        nginx/frontend, Spring Boot och MySQL. Så här hänger det ihop:
      </p>
      <p className="uh-intro">
        Byggt och drivet av mig, <a href="#om-mig">mer om mig längst ner</a>.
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
      <dl className="uh-stack">
        {stack.map(group => (
          <div className="uh-stack-group" key={group.label}>
            <dt>{group.label}</dt>
            <dd>
              <ul className="uh-chips">
                {group.items.map(item => (
                  <li className="uh-chip" key={item}>
                    {item}
                  </li>
                ))}
              </ul>
            </dd>
          </div>
        ))}
      </dl>

      <h2 id="om-mig">Vem har byggt det här?</h2>
      <section className="uh-about" aria-labelledby="om-mig">
        <DevAvatar size="lg" />
        <div className="uh-about-body">
          <p>
            Jag heter Andreas och är systemutvecklare med Java/Spring Boot och
            C#/.NET som huvudspår, och jag har också byggt frontend i React.
            Tidigare arbetade jag som automations- och robotingenjör och
            programmerade PLC-system och industrirobotar.
          </p>
          <p>
            Den här Raspberry Pi:n är min lekplats för Docker, CI/CD och nätverk,
            och nästa steg är att flytta allt till Kubernetes (k3s). Hemma kör jag
            också Home Assistant, där jag har automatiserat belysning, klimat och
            larm med sensorer, kameror och egenprogrammerade 3D-printade lampor.
            Allt når jag säkert utifrån via Tailscale, där en egen nod hemma
            fungerar som subnet router in till nätverket.
          </p>
          <ul className="uh-links">
            {aboutLinks.map(link => (
              <li key={link.label}>
                <a className="uh-link" href={link.href} {...externalLinkProps}>
                  {link.label}
                </a>
              </li>
            ))}
          </ul>
        </div>
      </section>
    </div>
  )
}
