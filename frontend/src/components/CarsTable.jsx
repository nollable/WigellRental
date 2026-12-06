import SortHeader from './SortHeader'
import { PencilIcon, TrashIcon } from './Icons'
import { formatPrice } from '../utils/format'
import '../styles/TableStyle.css'

export default function CarsTable({
  cars,
  onSort,
  sortConfig,
  onEdit,
  onDelete,
}) {
  const sort = { sortConfig, onSort }

  return (
    <div className="table-card">
      <table className="admin-table">
        <thead>
          <tr>
            <th>Bild</th>
            <SortHeader column="id" {...sort}>
              ID
            </SortHeader>
            <SortHeader column="name" {...sort}>
              Namn
            </SortHeader>
            <SortHeader column="model" {...sort}>
              Modell
            </SortHeader>
            <SortHeader column="type" {...sort}>
              Typ
            </SortHeader>
            <SortHeader column="price" {...sort}>
              Pris/dag
            </SortHeader>
            <SortHeader column="booked" {...sort}>
              Status
            </SortHeader>
            <th>
              <span className="visually-hidden">Åtgärder</span>
            </th>
          </tr>
        </thead>

        <tbody>
          {cars.map(car => (
            <tr key={car.id}>
              <td>
                {car.image ? (
                  <img
                    className="table-thumb"
                    src={`data:image/jpeg;base64,${car.image}`}
                    alt={car.name}
                  />
                ) : (
                  <span className="table-thumb" aria-hidden="true" />
                )}
              </td>
              <td className="cell-id">{car.id}</td>
              <td className="cell-strong">{car.name}</td>
              <td>{car.model}</td>
              <td className="cell-muted">{car.type}</td>
              <td>{formatPrice(car.price)} kr</td>
              <td>
                {car.booked ? (
                  <span className="badge badge-accent badge-dot">Uthyrd</span>
                ) : (
                  <span className="badge badge-success badge-dot">Ledig</span>
                )}
              </td>
              <td>
                <div className="table-actions">
                  <button
                    className="btn btn-ghost btn-sm btn-icon"
                    onClick={() => onEdit(car)}
                    title="Redigera"
                    aria-label="Redigera"
                  >
                    <PencilIcon size={17} />
                  </button>
                  <button
                    className="btn btn-danger btn-sm btn-icon"
                    onClick={() => onDelete(car.id)}
                    title="Ta bort"
                    aria-label="Ta bort"
                  >
                    <TrashIcon size={17} />
                  </button>
                </div>
              </td>
            </tr>
          ))}

          {cars.length === 0 && (
            <tr className="table-empty">
              <td colSpan="8">Inga bilar hittades.</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  )
}
