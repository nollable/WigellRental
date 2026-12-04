import { CarIcon } from './Icons'
import '../styles/CarCard.css'

// Bilkort med bild, typ, namn och egenskaper. Det som skiljer sig mellan
// sidorna (pris, knappar) skickas in som children och hamnar i kortets fot.
export default function CarTile({ car, badge, children }) {
  const features = [car.feature1, car.feature2, car.feature3].filter(Boolean)

  return (
    <article className="car-tile">
      <div className="car-tile-media">
        {car.image ? (
          <img
            src={`data:image/jpeg;base64,${car.image}`}
            alt={car.name}
            loading="lazy"
          />
        ) : (
          <CarIcon size={48} className="car-tile-placeholder" />
        )}
        {badge && <span className="car-tile-badge">{badge}</span>}
      </div>

      <div className="car-tile-body">
        {car.type && <span className="badge badge-accent">{car.type}</span>}
        <h2 className="car-tile-title">
          {car.name} <span className="car-tile-model">{car.model}</span>
        </h2>

        {features.length > 0 && (
          <ul className="car-tile-features">
            {features.map(f => (
              <li key={f}>{f}</li>
            ))}
          </ul>
        )}
      </div>

      <div className="car-tile-footer">{children}</div>
    </article>
  )
}

// Platshållare med samma form som kortet, visas medan bilarna laddas
export function CarTileSkeleton() {
  return (
    <div className="car-tile" aria-hidden="true">
      <span className="skeleton car-tile-media" />
      <div className="car-tile-body">
        <span className="skeleton" style={{ width: 70, height: 22 }} />
        <span className="skeleton" style={{ width: '60%', height: 24 }} />
        <span className="skeleton" style={{ width: '85%', height: 16 }} />
      </div>
      <div className="car-tile-footer">
        <span className="skeleton" style={{ width: 90, height: 24 }} />
        <span className="skeleton" style={{ width: 80, height: 34 }} />
      </div>
    </div>
  )
}
