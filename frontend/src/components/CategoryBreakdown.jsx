import { formatINR, label } from '../api/client'

export default function CategoryBreakdown({ summary }) {
  const rows = summary?.byCategory ?? []
  if (rows.length === 0) return <p className="muted">No expenses this month yet.</p>

  const max = Math.max(...rows.map((r) => Number(r.total)))
  const total = Number(summary.totalSpent) || 1

  return (
    <ul className="breakdown">
      {rows.map((r) => (
        <li key={r.category}>
          <div className="breakdown-row">
            <span>{label(r.category)}</span>
            <span>
              {formatINR(r.total)} <span className="muted small">({Math.round((Number(r.total) / total) * 100)}%)</span>
            </span>
          </div>
          <div className="bar">
            <div className="bar-fill" style={{ width: `${(Number(r.total) / max) * 100}%` }} />
          </div>
        </li>
      ))}
    </ul>
  )
}
