import { useState } from 'react'
import DatePicker, { registerLocale } from 'react-datepicker'
import { format } from 'date-fns'
import { sv } from 'date-fns/locale'
import 'react-datepicker/dist/react-datepicker.css'
import CarCard from '../components/CarCard'
import { CarTileSkeleton } from '../components/CarTile'
import { CalendarPlusIcon, CarIcon } from '../components/Icons'
import { pluralDays } from '../utils/format'
import '../styles/CarCard.css'
import '../styles/BookCar.css'

// Svenska månadsnamn och måndag som första veckodag i kalendern
registerLocale('sv', sv)

export default function BookCar() {
  const [availableCars, setAvailableCars] = useState([])
  const [dateRange, setDateRange] = useState([null, null])
  const [searching, setSearching] = useState(false)
  const [startDate, endDate] = dateRange

  const auth = localStorage.getItem('auth')
  const user = JSON.parse(localStorage.getItem('user'))

  // Hämta lediga bilar från BACKEND när två datum valts
  async function fetchAvailableCars(start, end) {
    // Lokal tid, inte UTC (toISOString() kan ge gårdagens datum)
    const from = format(start, 'yyyy-MM-dd')
    const to = format(end, 'yyyy-MM-dd')

    setSearching(true)
    try {
      const response = await fetch(
        `/api/v1/cars/available?from=${from}&to=${to}`,
        {
          headers: {
            Authorization: 'Basic ' + auth,
          },
        }
      )

      if (!response.ok) {
        console.error('Kunde inte hämta lediga bilar')
        setAvailableCars([])
        return
      }

      const data = await response.json()
      setAvailableCars(data)
    } catch (err) {
      console.error('Fel vid hämtning av lediga bilar', err)
      setAvailableCars([])
    } finally {
      setSearching(false)
    }
  }

  // Antal dagar
  function getTotalDays() {
    if (!startDate || !endDate) return 0

    const diff =
      (new Date(endDate) - new Date(startDate)) / (1000 * 60 * 60 * 24)

    return diff > 0 ? Math.ceil(diff) : 0
  }

  const totalDays = getTotalDays()

  // När användaren väljer datum
  function handleDateChange(update) {
    setDateRange(update)

    const [start, end] = update

    if (start && end) {
      fetchAvailableCars(start, end)
    }
  }

  const hasRange = Boolean(startDate && endDate)

  return (
    <div className="page-fade bookcar-page">
      <header className="page-header">
        <div>
          <p className="eyebrow">Bokning</p>
          <h1>Boka en bil</h1>
          <p className="page-subtitle">
            Välj datum, så visar vi vilka bilar som är lediga.
          </p>
        </div>
      </header>

      <div className="bookcar-layout">
        <aside className="bookcar-calendar">
          <DatePicker
            selectsRange
            startDate={startDate}
            endDate={endDate}
            onChange={handleDateChange}
            minDate={new Date()}
            locale="sv"
            inline
          />

          <dl className="bookcar-summary">
            <div>
              <dt>Hämtas</dt>
              <dd>{startDate ? format(startDate, 'd MMM', { locale: sv }) : '–'}</dd>
            </div>
            <div>
              <dt>Lämnas</dt>
              <dd>{endDate ? format(endDate, 'd MMM', { locale: sv }) : '–'}</dd>
            </div>
            <div>
              <dt>Längd</dt>
              <dd>{hasRange ? pluralDays(totalDays) : '–'}</dd>
            </div>
          </dl>
        </aside>

        <section className="bookcar-results" aria-live="polite">
          {!hasRange ? (
            <div className="empty-state">
              <span className="empty-state-icon">
                <CalendarPlusIcon size={26} />
              </span>
              <h2>Välj ett datumintervall</h2>
              <p>
                Klicka på första och sista dagen i kalendern. Bilarna står
                redan och väntar.
              </p>
            </div>
          ) : (
            <>
              <h2 className="bookcar-results-title">
                Lediga bilar
                <span className="badge">{pluralDays(totalDays)}</span>
              </h2>

              {searching ? (
                <div className="car-grid">
                  {Array.from({ length: 3 }, (_, i) => (
                    <CarTileSkeleton key={i} />
                  ))}
                </div>
              ) : availableCars.length === 0 ? (
                <div className="empty-state">
                  <span className="empty-state-icon">
                    <CarIcon size={26} />
                  </span>
                  <h2>Allt är uthyrt de dagarna</h2>
                  <p>Prova andra datum. Någon bil brukar dyka upp.</p>
                </div>
              ) : (
                <div className="car-grid">
                  {availableCars.map(car => (
                    <CarCard
                      key={car.id}
                      car={car}
                      totalDays={totalDays}
                      totalPrice={car.price * totalDays}
                      startDate={startDate}
                      endDate={endDate}
                      user={user}
                      auth={auth}
                    />
                  ))}
                </div>
              )}
            </>
          )}
        </section>
      </div>
    </div>
  )
}
