import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import CarTile, { CarTileSkeleton } from '../components/CarTile'
import { CarIcon } from '../components/Icons'
import { formatPrice } from '../utils/format'

const SORT_OPTIONS = [
  { key: 'name', label: 'Namn' },
  { key: 'type', label: 'Typ' },
  { key: 'price', label: 'Pris' },
]

export default function Cars() {
  const [cars, setCars] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [sortKey, setSortKey] = useState('name')

  const isLoggedIn = !!localStorage.getItem('auth')

  // === HÄMTA BILAR FRÅN BACKEND ===
  useEffect(() => {
    fetch('/api/v1/cars')
      .then(res => {
        if (!res.ok) {
          throw new Error('Kunde inte hämta bilar')
        }
        return res.json()
      })
      .then(data => {
        setCars(data)
        setLoading(false)
      })
      .catch(err => {
        console.error(err)
        setError(true)
        setLoading(false)
      })
  }, [])

  // === SORTERING ===
  const sortedCars = [...cars].sort((a, b) =>
    sortKey === 'price'
      ? a.price - b.price
      : String(a[sortKey]).localeCompare(String(b[sortKey]), 'sv'),
  )

  return (
    <div className="page-fade">
      <header className="page-header">
        <div>
          <p className="eyebrow">Flottan</p>
          <h1>Våra bilar</h1>
          <p className="page-subtitle">
            {loading
              ? 'Hämtar bilarna från garaget …'
              : `${cars.length} bilar, alla med fyra hjul. Vi har kollat.`}
          </p>
        </div>

        <div className="toolbar">
          <div className="segmented" role="group" aria-label="Sortera bilar">
            {SORT_OPTIONS.map(option => (
              <button
                key={option.key}
                type="button"
                aria-pressed={sortKey === option.key}
                onClick={() => setSortKey(option.key)}
              >
                {option.label}
              </button>
            ))}
          </div>
        </div>
      </header>

      {error ? (
        <div className="empty-state">
          <span className="empty-state-icon">
            <CarIcon size={26} />
          </span>
          <h2>Bilarna gick inte att hämta</h2>
          <p>Garaget svarar inte just nu. Försök igen om en stund.</p>
        </div>
      ) : (
        <div className="car-grid">
          {loading
            ? Array.from({ length: 6 }, (_, i) => <CarTileSkeleton key={i} />)
            : sortedCars.map(car => (
                <CarTile
                  key={car.id}
                  car={car}
                  badge={car.booked ? 'Uthyrd just nu' : null}
                >
                  <div className="price">
                    <span className="price-value">
                      {formatPrice(car.price)} kr
                    </span>
                    <span className="price-unit">per dag</span>
                  </div>
                  <Link
                    to={isLoggedIn ? '/bookcar' : '/login'}
                    className="btn btn-primary btn-sm"
                  >
                    Boka
                  </Link>
                </CarTile>
              ))}
        </div>
      )}
    </div>
  )
}
