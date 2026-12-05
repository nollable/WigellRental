import { devProfile } from '../data/devProfile'
import '../styles/DevProfile.css'

// Rund avatar. Utan src visas initialen på en gradient i accentfärgen;
// skicka in src när det finns ett riktigt foto.
// Dekorativ (aria-hidden) eftersom namnet alltid står bredvid.
export default function DevAvatar({ size = 'md', src }) {
  return (
    <span className={`uh-avatar uh-avatar-${size}`} aria-hidden="true">
      {src ? <img src={src} alt="" /> : devProfile.initial}
    </span>
  )
}
