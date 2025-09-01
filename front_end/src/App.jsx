
import React, { useMemo, useState } from 'react'
import SearchBar from './components/SearchBar.jsx'
import OrdersTable from './components/OrdersTable.jsx'
import data from './data/orders.json'
import { withinDateRange } from './lib/utils.js'

export default function App() {
  // filters that are currently applied
  const [filters, setFilters] = useState({
    period: 'Transmission',
    status: 'Waiting',
    from: '2023-01-01',
    to: '2023-01-31',
    q: ''
  })

  const filtered = useMemo(() => {
    return data
      .filter(o => o.status === filters.status)
      .filter(o => withinDateRange(o.orderDate, filters.from, filters.to))
      .filter(o => {
        if (!filters.q) return true
        const q = filters.q.toLowerCase()
        return (
          o.account.toLowerCase().includes(q) ||
          o.operation.toLowerCase().includes(q) ||
          o.symbol.toLowerCase().includes(q) ||
          (o.description || '').toLowerCase().includes(q)
        )
      })
  }, [filters])

  return (
    <div className="min-h-screen">
      <div className="max-w-7xl mx-auto p-4 md:p-6 space-y-4">
        <SearchBar value={filters} onSearch={setFilters} count={filtered.length} />
        <OrdersTable rows={filtered} />
      </div>
    </div>
  )
}
