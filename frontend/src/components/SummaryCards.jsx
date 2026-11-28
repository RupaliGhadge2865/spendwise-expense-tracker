import { useState } from 'react'
import { formatINR } from '../api/client'

export default function SummaryCards({ summary, onSetBudget }) {
  const [budgetInput, setBudgetInput] = useState('')
  if (!summary) return null

  const pct = summary.percentUsed == null ? null : Number(summary.percentUsed)
  const change = summary.changeFromPreviousPercent == null ? null : Number(summary.changeFromPreviousPercent)

  const submitBudget = (e) => {
    e.preventDefault()
    if (Number(budgetInput) > 0) {
      onSetBudget(Number(budgetInput))
      setBudgetInput('')
    }
  }

  return (
    <div className="stats">
      <div className="card stat">
        <span className="muted">Total spent</span>
        <strong>{formatINR(summary.totalSpent)}</strong>
        <span className="muted small">{summary.transactionCount} expenses</span>
      </div>

      <div className="card stat">
        <span className="muted">vs last month</span>
        <strong className={change == null ? '' : change > 0 ? 'bad' : 'good'}>
          {change == null ? '—' : `${change > 0 ? '+' : ''}${change}%`}
        </strong>
        <span className="muted small">Last month: {formatINR(summary.previousMonthSpent)}</span>
      </div>

      <div className="card stat">
        <span className="muted">Monthly budget</span>
        {summary.budget == null ? (
          <form onSubmit={submitBudget} className="budget-form">
            <input
              type="number"
              min="1"
              placeholder="Set budget (₹)"
              value={budgetInput}
              onChange={(e) => setBudgetInput(e.target.value)}
            />
            <button className="btn" type="submit">Save</button>
          </form>
        ) : (
          <>
            <strong className={summary.overBudget ? 'bad' : ''}>
              {summary.overBudget
                ? `Over by ${formatINR(-summary.remaining)}`
                : `${formatINR(summary.remaining)} left`}
            </strong>
            <div className="progress" aria-label={`${pct}% of budget used`}>
              <div
                className={`progress-fill ${pct >= 100 ? 'over' : pct >= 80 ? 'warn' : ''}`}
                style={{ width: `${Math.min(pct, 100)}%` }}
              />
            </div>
            <span className="muted small">
              {pct}% of {formatINR(summary.budget)} used
            </span>
            <form onSubmit={submitBudget} className="budget-form compact">
              <input
                type="number"
                min="1"
                placeholder="Change budget"
                value={budgetInput}
                onChange={(e) => setBudgetInput(e.target.value)}
              />
              <button className="btn secondary" type="submit">Update</button>
            </form>
          </>
        )}
      </div>
    </div>
  )
}
