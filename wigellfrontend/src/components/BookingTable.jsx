import SortHeader from './SortHeader'
import { PencilIcon, ReturnIcon, TrashIcon } from './Icons'
import '../styles/TableStyle.css'

export default function BookingTable({
  bookings,
  onSort,
  sortConfig,
  onReturn,
  onDelete,
  onEdit,
}) {
  const sort = { sortConfig, onSort }

  return (
    <div className="table-card">
      <table className="admin-table">
        <thead>
          <tr>
            <SortHeader column="id" {...sort}>
              ID
            </SortHeader>
            <SortHeader column="username" {...sort}>
              Kund
            </SortHeader>
            <SortHeader column="carId" {...sort}>
              Bil
            </SortHeader>
            <SortHeader column="fromDate" {...sort}>
              Från
            </SortHeader>
            <SortHeader column="toDate" {...sort}>
              Till
            </SortHeader>
            <SortHeader column="active" {...sort}>
              Status
            </SortHeader>
            <th>
              <span className="visually-hidden">Åtgärder</span>
            </th>
          </tr>
        </thead>

        <tbody>
          {bookings.map(b => (
            <tr key={b.id}>
              <td className="cell-id">{b.id}</td>
              <td>
                <span className="cell-strong">{b.username}</span>{' '}
                <span className="cell-muted">#{b.userId}</span>
              </td>
              <td className="cell-muted">Bil #{b.carId}</td>
              <td>{b.fromDate}</td>
              <td>{b.toDate}</td>
              <td>
                {b.active ? (
                  <span className="badge badge-success badge-dot">Aktiv</span>
                ) : (
                  <span className="badge">Avslutad</span>
                )}
              </td>
              <td>
                <div className="table-actions">
                  <button
                    className="btn btn-ghost btn-sm btn-icon"
                    onClick={() => onEdit(b)}
                    title="Redigera"
                    aria-label="Redigera"
                  >
                    <PencilIcon size={17} />
                  </button>
                  <button
                    className="btn btn-ghost btn-sm btn-icon"
                    onClick={() => onReturn(b.id)}
                    title="Returnera"
                    aria-label="Returnera"
                    disabled={!b.active}
                  >
                    <ReturnIcon size={17} />
                  </button>
                  <button
                    className="btn btn-danger btn-sm btn-icon"
                    onClick={() => onDelete(b.id)}
                    title="Ta bort"
                    aria-label="Ta bort"
                  >
                    <TrashIcon size={17} />
                  </button>
                </div>
              </td>
            </tr>
          ))}

          {bookings.length === 0 && (
            <tr className="table-empty">
              <td colSpan="7">Inga bokningar.</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  )
}
