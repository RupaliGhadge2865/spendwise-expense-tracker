import { useState } from 'react'
import { CATEGORIES, PAYMENT_MODES, label, localDate } from '../api/client'

const today = () => localDate()

const empty = { title: '', amount: '', category: 'FOOD', paymentMode: 'UPI', expenseDate: today(), note: '' }

export default function ExpenseForm({ initial, onSave, onCancel }) {
  const [form, setForm] = useState(initial ? { ...initial, note: initial.note ?? '' } : empty)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setSaving(true)
    try {
      await onSave({ ...form, amount: Number(form.amount) })
      if (!initial) setForm({ ...empty, expenseDate: form.expenseDate })
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="form" onSubmit={submit}>
      <label>
        Title
        <input value={form.title} onChange={update('title')} maxLength={100} required />
      </label>
      <div className="row">
        <label>
          Amount (₹)
          <input type="number" step="0.01" min="0.01" value={form.amount} onChange={update('amount')} required />
        </label>
        <label>
          Date
          <input type="date" max={today()} value={form.expenseDate} onChange={update('expenseDate')} required />
        </label>
      </div>
      <div className="row">
        <label>
          Category
          <select value={form.category} onChange={update('category')}>
            {CATEGORIES.map((c) => (
              <option key={c} value={c}>{label(c)}</option>
            ))}
          </select>
        </label>
        <label>
          Paid with
          <select value={form.paymentMode} onChange={update('paymentMode')}>
            {PAYMENT_MODES.map((p) => (
              <option key={p} value={p}>{label(p)}</option>
            ))}
          </select>
        </label>
      </div>
      <label>
        Note (optional)
        <input value={form.note} onChange={update('note')} maxLength={255} />
      </label>
      {error && <p className="error">{error}</p>}
      <div className="actions">
        <button className="btn" type="submit" disabled={saving}>
          {saving ? 'Saving…' : initial ? 'Save changes' : 'Add expense'}
        </button>
        {initial && (
          <button className="btn secondary" type="button" onClick={onCancel}>Cancel</button>
        )}
      </div>
    </form>
  )
}
