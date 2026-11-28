// Small wrapper around fetch for the SpendWise backend.
const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

async function request(path, options = {}) {
  // Only send Content-Type with a body, so simple GETs don't trigger a CORS preflight.
  const headers = options.body ? { 'Content-Type': 'application/json' } : {}
  const res = await fetch(`${BASE_URL}${path}`, { ...options, headers })
  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    const fieldErrors = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
    throw new Error(fieldErrors || data?.message || `Request failed (${res.status})`)
  }
  return data
}

export const api = {
  listExpenses: (params) => request(`/api/expenses?${new URLSearchParams(params)}`),
  createExpense: (body) => request('/api/expenses', { method: 'POST', body: JSON.stringify(body) }),
  updateExpense: (id, body) => request(`/api/expenses/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteExpense: (id) => request(`/api/expenses/${id}`, { method: 'DELETE' }),
  monthlySummary: (month) => request(`/api/reports/monthly/${month}`),
  setBudget: (month, limitAmount) =>
    request(`/api/budgets/${month}`, { method: 'PUT', body: JSON.stringify({ limitAmount }) }),
  exportUrl: (from, to) => `${BASE_URL}/api/expenses/export?from=${from}&to=${to}`,
}

export const CATEGORIES = ['FOOD', 'TRAVEL', 'SHOPPING', 'BILLS', 'HEALTH', 'EDUCATION', 'ENTERTAINMENT', 'OTHER']
export const PAYMENT_MODES = ['CASH', 'UPI', 'CARD', 'NET_BANKING']

export const formatINR = (value) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(
    Number(value || 0),
  )

const LABELS = { UPI: 'UPI', NET_BANKING: 'Net banking' }
export const label = (value) => LABELS[value] ?? value.charAt(0) + value.slice(1).toLowerCase().replace('_', ' ')

// Local date as "YYYY-MM-DD" (toISOString() would use UTC and can be off by a day in India).
export const localDate = (d = new Date()) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
