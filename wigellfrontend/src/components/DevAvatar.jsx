import { devProfile } from '../data/devProfile'
import '../styles/DevProfile.css'

// Porträttfoto med rundade hörn. Dekorativt (tom alt) eftersom namnet
// alltid står bredvid.
export default function DevAvatar({ size = 'md' }) {
  return (
    <img
      className={`uh-avatar uh-avatar-${size}`}
      src={devProfile.photo}
      alt=""
      loading="lazy"
      decoding="async"
    />
  )
}
