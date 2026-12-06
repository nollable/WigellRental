import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { differenceInCalendarDays, format, parseISO } from 'date-fns'
import { sv } from 'date-fns/locale'
import { getErrorMessage } from '../utils/apiError'
import { activeOfTotal, pluralDays } from '../utils/format'
import { CarIcon, ClipboardIcon } from '../components/Icons'
import '../styles/Bookings.css'

const SORT_OPTIONS = [
  { key: 'none', label: 'Alla' },
  { key: 'active', label: 'Aktiva först' },
  { key: 'inactive', label: 'Avslutade först' },
]

// "2026-12-08" → "8 dec. 2026"
const formatDate = iso => format(parseISO(iso), 'd MMM yyyy', { locale: sv })

export default function Bookings() {
  const [bookings, setBookings] = useState([])
  const [cars, setCars] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [sortOrder, setSortOrder] = useState('none')

  const auth = localStorage.getItem('auth')

  // === STEG 1: Hämta alla bokningar för inloggad user ===
  useEffect(() => {
    async function fetchBookings() {
      try {
        const response = await fetch(
          '/api/v1/bookings/me',
          {
            headers: {
              Authorization: 'Basic ' + auth,
            },
          }
        )

        // Inga bokningar ger 200 med en tom lista, så !ok betyder ett riktigt fel
        if (!response.ok) {
          setError(
            await getErrorMessage(response, 'Kunde inte hämta dina bokningar.')
          )
          return
        }

        const data = await response.json()
        setBookings(data)
      } catch (err) {
        console.error('Fel vid hämtning av bokningar:', err)
        setError('Kunde inte hämta dina bokningar.')
      } finally {
        setLoading(false)
      }
    }

    fetchBookings()
  }, [auth])

  // === STEG 2: Hämta info om bilarna som är kopplade till bokningarna ===
  useEffect(() => {
    async function loadCars() {
      for (const booking of bookings) {
        const carId = booking.carId

        // Om bilen redan är hämtad — hoppa över
        if (cars[carId]) continue

        try {
          const response = await fetch(
            `/api/v1/cars/${carId}`,
            {
              headers: {
                Authorization: 'Basic ' + auth,
              },
            }
          )

          if (!response.ok) continue

          const car = await response.json()

          setCars(prev => ({
            ...prev,
            [carId]: car,
          }))
        } catch (error) {
          console.error('Fel vid hämtning av bil:', error)
        }
      }
    }

    if (bookings.length > 0) {
      loadCars()
    }
  }, [bookings, cars, auth])

  function getSortedBookings() {
    const sorted = [...bookings]

    if (sortOrder === 'active') {
      sorted.sort((a, b) => Number(b.active) - Number(a.active))
    }

    if (sortOrder === 'inactive') {
      sorted.sort((a, b) => Number(a.active) - Number(b.active))
    }

    return sorted
  }

  const activeCount = bookings.filter(b => b.active).length

  return (
    <div className="page-fade">
      <header className="page-header">
        <div>
          <p className="eyebrow">Mitt konto</p>
          <h1>Mina bokningar</h1>
          <p className="page-subtitle">
            {loading
              ? 'Letar fram dina bokningar …'
              : activeOfTotal(activeCount, bookings.length)}
          </p>
        </div>

        {bookings.length > 1 && (
          <div className="segmented" role="group" aria-label="Sortera bokningar">
            {SORT_OPTIONS.map(option => (
              <button
                key={option.key}
                type="button"
                aria-pressed={sortOrder === option.key}
                onClick={() => setSortOrder(option.key)}
              >
                {option.label}
              </button>
            ))}
          </div>
        )}
      </header>

      {error && <p className="notice notice-error">{error}</p>}

      {loading ? (
        <div className="bookings-list" aria-hidden="true">
          {Array.from({ length: 3 }, (_, i) => (
            <span key={i} className="skeleton" style={{ height: 112 }} />
          ))}
        </div>
      ) : !error && bookings.length === 0 ? (
        <div className="empty-state">
          <span className="empty-state-icon">
            <ClipboardIcon size={26} />
          </span>
          <h2>Inga bokningar än</h2>
          <p>Bilarna står och väntar. Vissa har till och med tvättats.</p>
          <Link to="/bookcar" className="btn btn-primary">
            Boka en bil
          </Link>
        </div>
      ) : (
        <ul className="bookings-list">
          {getSortedBookings().map(booking => {
            const car = cars[booking.carId]
            const days = differenceInCalendarDays(
              parseISO(booking.toDate),
              parseISO(booking.fromDate),
            )

            return (
              <li key={booking.id} className="booking-card">
                <div className="booking-thumb">
                  {car?.image ? (
                    <img
                      src={`data:image/jpeg;base64,${car.image}`}
                      alt={car.name}
                    />
                  ) : (
                    <CarIcon size={32} />
                  )}
                </div>

                <div className="booking-info">
                  <p className="booking-id">Bokning #{booking.id}</p>
                  <h2 className="booking-car">
                    {car ? (
                      <>
                        {car.name} <span>{car.model}</span>
                      </>
                    ) : (
                      <span className="skeleton" style={{ width: 140, height: 22 }} />
                    )}
                  </h2>
                  <p className="booking-dates">
                    {formatDate(booking.fromDate)}
                    <span aria-hidden="true"> → </span>
                    <span className="visually-hidden"> till </span>
                    {formatDate(booking.toDate)}
                    <span className="booking-days">{pluralDays(days)}</span>
                  </p>
                </div>

                <span
                  className={
                    booking.active
                      ? 'badge badge-success badge-dot'
                      : 'badge'
                  }
                >
                  {booking.active ? 'Aktiv' : 'Avslutad'}
                </span>
              </li>
            )
          })}
        </ul>
      )}
    </div>
  )
}
