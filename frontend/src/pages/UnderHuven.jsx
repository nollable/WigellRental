import {
  ArrowDown,
  ArrowRight,
  ArrowUpRight,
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
import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import DevAvatar from '../components/DevAvatar'
import {
  devFacts,
  devProfile,
  devLinks,
  externalLinkProps,
} from '../data/devProfile'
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
    href: 'https://github.com/nollable/kson-rental',
  },
  {
    icon: Workflow,
    title: 'GitHub Actions',
    text: 'CI bygger multi-arch-images (amd64 + arm64) för frontend och backend.',
    href: 'https://github.com/nollable/kson-rental/actions',
  },
  {
    icon: Package,
    title: 'ghcr.io',
    text: 'Färdiga images pushas till GitHub Container Registry.',
    href: 'https://github.com/nollable?tab=packages&repo_name=kson-rental',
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

// Understruken textlänk med en liten pil som visar att den öppnas externt
function ExternalLink({ link }) {
  return (
    <a className="uh-link" href={link.href} {...externalLinkProps}>
      {link.label}
      <ArrowUpRight size={15} strokeWidth={2} aria-hidden="true" />
    </a>
  )
}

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
  // React Router scrollar inte till #ankare själv, t.ex. från sidfotens kundtjänstlänk
  const { hash, key } = useLocation()

  useEffect(() => {
    if (!hash) return
    const target = document.getElementById(decodeURIComponent(hash.slice(1)))
    if (!target) return
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    const frame = requestAnimationFrame(() =>
      target.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'start' })
    )
    return () => cancelAnimationFrame(frame)
  }, [hash, key])

  return (
    <div className="page-fade under-huven">
      <h1>Under huven</h1>

      <p className="uh-byline">
        <span>
          Skolprojekt, byggt och driftat av{' '}
          <a className="uh-byline-name" href="#om-mig">
            {devProfile.name}
          </a>
          , systemutvecklare. {devProfile.seeking} inom backend, fullstack,
          frontend eller DevOps/infra.
        </span>
        <span className="uh-links">
          <ExternalLink link={devLinks.linkedin} />
          <ExternalLink link={devLinks.github} />
        </span>
      </p>

      <p className="uh-intro">
        kson rental körs inte i något stort moln, utan på en Raspberry Pi
        (ARM64) hemma. Allt startas med Docker Compose, en container var för
        nginx/frontend, Spring Boot och MySQL. Så här hänger det ihop:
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
            Jag heter Andreas och är systemutvecklare. Mest Java och Spring
            Boot, numera även C# och .NET, och lite React när det behövs. Innan
            dess programmerade jag PLC-system och industrirobotar som
            automations- och robotingenjör, så jag har alltid gillat när kod får
            saker att hända i verkligheten.
          </p>
          <p>
            Den här sidan körs på en Raspberry Pi som är min lekplats för
            Docker, CI/CD och nätverk. Infra och DevOps är det jag tycker är
            riktigt roligt att pilla med, och något jag gärna vill jobba mer
            med. Just nu håller jag på att flytta allt till k3s på en Pi till,
            mest för att se om jag kan.{' '}
            <span className="uh-aside">(...eller i alla fall försöker)</span>
          </p>
          <p>
            Hemma styr Home Assistant belysning, klimat och larm. Några av
            lamporna har jag programmerat själv, och en del delar har jag
            3D-printat. Allt når jag utifrån via Tailscale, och nu testar jag
            att köra mer AI lokalt, både hemma och i mitt eget arbetsflöde.
          </p>
          <p className="uh-links">
            {aboutLinks.map(link => (
              <ExternalLink key={link.label} link={link} />
            ))}
          </p>
        </div>
        <dl className="uh-facts">
          {devFacts.map(fact => (
            <div key={fact.label}>
              <dt>{fact.label}</dt>
              <dd>{fact.value}</dd>
            </div>
          ))}
        </dl>
      </section>
    </div>
  )
}
