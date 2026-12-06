import SortHeader from './SortHeader'
import { PencilIcon, TrashIcon } from './Icons'
import '../styles/TableStyle.css'

export default function UsersTable({
  users,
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
            <SortHeader column="id" {...sort}>
              ID
            </SortHeader>
            <SortHeader column="username" {...sort}>
              Användarnamn
            </SortHeader>
            <SortHeader column="role" {...sort}>
              Roll
            </SortHeader>
            <th>
              <span className="visually-hidden">Åtgärder</span>
            </th>
          </tr>
        </thead>

        <tbody>
          {users.map(u => (
            <tr key={u.id}>
              <td className="cell-id">{u.id}</td>
              <td className="cell-strong">{u.username}</td>
              <td>
                {u.role === 'ROLE_ADMIN' ? (
                  <span className="badge badge-accent">Admin</span>
                ) : (
                  <span className="badge">Kund</span>
                )}
              </td>
              <td>
                <div className="table-actions">
                  <button
                    className="btn btn-ghost btn-sm btn-icon"
                    onClick={() => onEdit(u)}
                    title="Redigera"
                    aria-label="Redigera"
                  >
                    <PencilIcon size={17} />
                  </button>
                  <button
                    className="btn btn-danger btn-sm btn-icon"
                    onClick={() => onDelete(u.id)}
                    title="Ta bort"
                    aria-label="Ta bort"
                  >
                    <TrashIcon size={17} />
                  </button>
                </div>
              </td>
            </tr>
          ))}

          {users.length === 0 && (
            <tr className="table-empty">
              <td colSpan="4">Inga användare hittades.</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  )
}
