// Kolumnrubrik som sorterar tabellen vid klick (eller Enter/mellanslag)
export default function SortHeader({ column, sortConfig, onSort, children }) {
  const active = sortConfig?.key === column
  const ascending = sortConfig?.direction === 'asc'

  return (
    <th
      aria-sort={active ? (ascending ? 'ascending' : 'descending') : 'none'}
      tabIndex={0}
      onClick={() => onSort(column)}
      onKeyDown={e => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault()
          onSort(column)
        }
      }}
    >
      {children}
      {active && (
        <span className="sort-arrow" aria-hidden="true">
          {ascending ? '▲' : '▼'}
        </span>
      )}
    </th>
  )
}
