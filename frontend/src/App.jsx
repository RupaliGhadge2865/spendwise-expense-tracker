import { useCallback, useEffect, useState } from 'react'
import { api, localDate } from './api/client'
import SummaryCards from './components/SummaryCards'
import CategoryBreakdown from './components/CategoryBreakdown'
import ExpenseForm from './components/ExpenseForm'
import ExpenseTable from './components/ExpenseTable'

const currentMonth = () => localDate().slice(0, 7) // "YYYY-MM"

function monthRange(month) {
  const [y, m] = month.split('-').map(Number)
  const last = new Date(y, m, 0).getDate()
  return { from: `${month}-01`, to: `${month}-${String(last).padStart(2, '0')}` }
}

export default function App() {
  const [month, setMonth] = useState(currentMonth())
  const [summary, setSummary] = useState(null)
  const [expenses, setExpenses] = useState({ content: [], totalPages: 0, page: 0 })
  const [filters, setFilters] = useState({ category: '', keyword: '' })
  const [page, setPage] = useState(0)
  const [editing, setEditing] = useState(null)
  const [error, setError] = useState('')

  const { from, to } = monthRange(month)

  const load = useCallback(async () => {
    setError('')
    try {
      const params = { from, to, page, size: 8, sort: 'expenseDate,desc' }
      if (filters.category) params.category = filters.category
      if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
      const [s, list] = await Promise.all([api.monthlySummary(month), api.listExpenses(params)])
      setSummary(s)
      setExpenses(list)
    } catch (e) {
      setError(`Could not load data: ${e.message}. Is the backend running on port 8080?`)
    }
  }, [month, from, to, page, filters])

  useEffect(() => {
    load()
  }, [load])

  const handleSave = async (data) => {
    if (editing) {
      await api.updateExpense(editing.id, data)
      setEditing(null)
    } else {
      await api.createExpense(data)
    }
    await load()
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this expense?')) return
    try {
      await api.deleteExpense(id)
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  const handleBudget = async (amount) => {
    try {
      await api.setBudget(month, amount)
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <div className="app">
      <header className="header">
        <div>
          <h1>SpendWise</h1>
          <p className="muted">Track spending, set a monthly budget, see where your money goes.</p>
        </div>
        <div className="header-actions">
          <input
            type="month"
            value={month}
            onChange={(e) => {
              setMonth(e.target.value)
              setPage(0)
            }}
            aria-label="Month"
          />
          <a className="btn secondary" href={api.exportUrl(from, to)}>
            Export CSV
          </a>
        </div>
      </header>

      {error && <div className="alert">{error}</div>}

      <SummaryCards summary={summary} onSetBudget={handleBudget} />

      <div className="grid">
        <section className="card">
          <h2>{editing ? 'Edit expense' : 'Add expense'}</h2>
          <ExpenseForm
            key={editing?.id ?? 'new'}
            initial={editing}
            onSave={handleSave}
            onCancel={() => setEditing(null)}
          />
        </section>
        <section className="card">
          <h2>Spending by category</h2>
          <CategoryBreakdown summary={summary} />
        </section>
      </div>

      <section className="card">
        <ExpenseTable
          data={expenses}
          filters={filters}
          onFilterChange={(f) => {
            setFilters(f)
            setPage(0)
          }}
          onPageChange={setPage}
          onEdit={setEditing}
          onDelete={handleDelete}
        />
      </section>
    </div>
  )
}
