import { Link } from 'react-router-dom'
import { ArrowRight, ArrowUpRight } from 'lucide-react'
import { devLinks, externalLinkProps } from '../data/devProfile'
import '../styles/Footer.css'

// Sidfot längst ner i innehållsytan på alla sidor
export default function Footer() {
  const year = new Date().getFullYear()

  return (
    <footer className="ft">
      <div className="ft-cols">
        <section className="ft-col">
          <h2 className="ft-title">kson rental</h2>
          <p>Bilar att hyra. Typ. Drivs av en Raspberry Pi i ett hörn.</p>
        </section>

        <section className="ft-col">
          <h2 className="ft-title">Kundtjänst</h2>
          <p>
            Frågor, klagomål eller beröm? Hela kundtjänsten består av en (1)
            utvecklare.
          </p>
          <Link to="/under-huven#om-mig" className="ft-cta">
            Prata med kundtjänst
            <ArrowRight size={16} strokeWidth={1.8} aria-hidden="true" />
          </Link>
        </section>

        <section className="ft-col">
          <h2 className="ft-title">Öppettider</h2>
          <dl className="ft-hours">
            <dt>Servern</dt>
            <dd>Dygnet runt</dd>
            <dt>Kundtjänsten</dt>
            <dd>När han är vaken</dd>
          </dl>
        </section>
      </div>

      <div className="ft-bottom">
        <p>
          © {year} kson rental. Inga riktiga bilar skadades under utvecklingen
          av den här sidan.
        </p>
        <ul className="ft-links">
          <li>
            <Link to="/under-huven">Under huven</Link>
          </li>
          <li>
            <a href={devLinks.repo.href} {...externalLinkProps}>
              Källkoden på GitHub
              <ArrowUpRight size={14} strokeWidth={1.8} aria-hidden="true" />
            </a>
          </li>
        </ul>
      </div>
    </footer>
  )
}
