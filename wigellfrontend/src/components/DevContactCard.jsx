import DevAvatar from './DevAvatar'
import OpenToWorkPill from './OpenToWorkPill'
import { devProfile, devLinks, externalLinkProps } from '../data/devProfile'
import '../styles/DevProfile.css'

// Visas i högerpanelen på /under-huven i stället för kampanjkorten
export default function DevContactCard() {
  const { linkedin, github, repo } = devLinks

  return (
    <div className="uh-contact-card">
      <DevAvatar size="lg" />
      <div className="uh-contact-info">
        <strong className="uh-contact-name">{devProfile.name}</strong>
        <span className="uh-contact-title">{devProfile.title}</span>
        <OpenToWorkPill />
      </div>
      <ul className="uh-contact-links">
        <li>
          <a className="btn btn-primary" href={linkedin.href} {...externalLinkProps}>
            {linkedin.label}
          </a>
        </li>
        <li>
          <a className="btn btn-ghost" href={github.href} {...externalLinkProps}>
            {github.label}
          </a>
        </li>
        <li>
          <a className="btn btn-ghost" href={repo.href} {...externalLinkProps}>
            {repo.label}
          </a>
        </li>
      </ul>
    </div>
  )
}
