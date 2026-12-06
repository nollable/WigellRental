// Uppgifter om utvecklaren som visas på Under huven och i sidopanelens
// kontaktkort. Ändra här så uppdateras alla ställen.
export const devProfile = {
  name: 'Andreas',
  title: 'Systemutvecklare',
  photo: '/images/andreas.jpg',
  seeking: 'Söker jobb i Stockholm',
}

// Korta fakta bredvid texten i "Vem har byggt det här?"
export const devFacts = [
  { label: 'Jobbar med', value: 'Java/Spring Boot, C#/.NET, React' },
  { label: 'Tidigare', value: 'Automation, PLC och industrirobotar' },
  {
    label: 'Hemma',
    value:
      'Raspberry Pis, Home Assistant, Tailscale, ESP32, Arduino, AI, Automationer',
  },
  { label: 'Just nu', value: 'Flyttar allt till Kubernetes (k3s)' },
  { label: 'Härnäst', value: 'AWS och Azure, Python, Claude-certifiering' },
]

export const devLinks = {
  linkedin: {
    label: 'LinkedIn',
    href: 'https://www.linkedin.com/in/andreas-karlsson-se/',
  },
  github: { label: 'GitHub', href: 'https://github.com/nollable' },
  repo: {
    label: 'Källkoden för den här sidan',
    href: 'https://github.com/nollable/WigellRental',
  },
}

export const externalLinkProps = {
  target: '_blank',
  rel: 'noopener noreferrer',
}
