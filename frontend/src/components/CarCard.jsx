import { format } from 'date-fns'
import { getErrorMessage } from '../utils/apiError'
import { formatPrice, pluralDays } from '../utils/format'
import CarTile from './CarTile'

export default function CarCard({
  car,
  totalDays,
  totalPrice,
  startDate,
  endDate,
  user,
  auth,
}) {
  async function handleBook() {
    if (!user || !auth) {
      alert('Du måste vara inloggad')
      return
    }

    // userId skickas inte; backend tar det från den inloggade användaren.
    // Datumen formateras i lokal tid. toISOString() ger UTC, så "idag" valt i Sverige
    // kunde bli gårdagens datum och nekas av backenden.
    const bookingRequest = {
      carId: car.id,
      fromDate: format(startDate, 'yyyy-MM-dd'),
      toDate: format(endDate, 'yyyy-MM-dd'),
    }

    const res = await fetch('/api/v1/bookings', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: 'Basic ' + auth,
      },
      body: JSON.stringify(bookingRequest),
    })

    if (!res.ok) {
      alert(await getErrorMessage(res, 'Bokning misslyckades'))
      return
    }

    alert('Bokningen lyckades!')
  }

  return (
    <CarTile car={car}>
      <div className="price">
        <span className="price-value">{formatPrice(totalPrice)} kr</span>
        <span className="price-unit">
          {formatPrice(car.price)} kr × {pluralDays(totalDays)}
        </span>
      </div>
      <button onClick={handleBook} className="btn btn-primary btn-sm">
        Boka
      </button>
    </CarTile>
  )
}
