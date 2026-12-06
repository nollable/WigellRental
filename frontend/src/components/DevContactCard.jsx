import { ArrowUpRight } from 'lucide-react'
import DevAvatar from './DevAvatar'
import { devProfile, devLinks, externalLinkProps } from '../data/devProfile'
import '../styles/DevProfile.css'

const links = [devLinks.linkedin, devLinks.github, devLinks.repo]

// Visas i högerpanelen på /under-huven i stället för kampanjkorten
export default function DevContactCard() {
  return (
    <div className="uh-contact-card">
      <div className="uh-contact-head">
        <DevAvatar />
        <div>
          <strong className="uh-contact-name">{devProfile.name}</strong>
          <span className="uh-contact-title">{devProfile.title}</span>
        </div>
      </div>
      <p className="uh-contact-status">{devProfile.seeking}</p>
      <ul className="uh-contact-links">
        {links.map(link => (
          <li key={link.label}>
            <a href={link.href} {...externalLinkProps}>
              {link.label}
              <ArrowUpRight size={16} strokeWidth={1.8} aria-hidden="true" />
            </a>
          </li>
        ))}
      </ul>
    </div>
  )
}
