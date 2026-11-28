import { CATEGORIES, formatINR, label } from '../api/client'

export default function ExpenseTable({ data, filters, onFilterChange, onPageChange, onEdit, onDelete }) {
  const { content = [], page = 0, totalPages = 0 } = data

  return (
    <>
      <div className="table-header">
        <h2>Expenses</h2>
        <div className="filters">
          <input
            placeholder="Search title…"
            value={filters.keyword}
            onChange={(e) => onFilterChange({ ...filters, keyword: e.target.value })}
          />
          <select value={filters.category} onChange={(e) => onFilterChange({ ...filters, category: e.target.value })}>
            <option value="">All categories</option>
            {CATEGORIES.map((c) => (
              <option key={c} value={c}>{label(c)}</option>
            ))}
          </select>
        </div>
      </div>

      {content.length === 0 ? (
        <p className="muted">No expenses match these filters.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Date</th>
                <th>Title</th>
                <th>Category</th>
                <th>Paid with</th>
                <th className="num">Amount</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {content.map((e) => (
                <tr key={e.id}>
                  <td>{e.expenseDate}</td>
                  <td>
                    {e.title}
                    {e.note && <div className="muted small">{e.note}</div>}
                  </td>
                  <td><span className="tag">{label(e.category)}</span></td>
                  <td>{label(e.paymentMode)}</td>
                  <td className="num">{formatINR(e.amount)}</td>
                  <td className="row-actions">
                    <button className="link" onClick={() => onEdit(e)}>Edit</button>
                    <button className="link danger" onClick={() => onDelete(e.id)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {totalPages > 1 && (
        <div className="pager">
          <button className="btn secondary" disabled={page === 0} onClick={() => onPageChange(page - 1)}>
            Previous
          </button>
          <span className="muted">Page {page + 1} of {totalPages}</span>
          <button className="btn secondary" disabled={page + 1 >= totalPages} onClick={() => onPageChange(page + 1)}>
            Next
          </button>
        </div>
      )}
    </>
  )
}
