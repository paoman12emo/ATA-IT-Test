
import React, { useEffect, useState } from 'react'

export default function SearchBar({ value, onSearch, count = 0 }) {
  const [form, setForm] = useState(value)

  // keep local state in sync if parent changes
  useEffect(() => setForm(value), [value])

  const set = (k, v) => setForm(prev => ({ ...prev, [k]: v }))
  const submit = (e) => {
    e.preventDefault()
    onSearch?.(form)
  }

  return (
    <div className="card p-3 md:p-4">
      <div className="flex items-center justify-between mb-2">
        <div className="text-sm text-slate-700 font-semibold">Search</div>
        <div className="text-xs text-slate-500">Search results : <span className="font-semibold">{count}</span></div>
      </div>

      <form onSubmit={submit} className="grid grid-cols-2 md:grid-cols-12 gap-2 md:gap-3 items-end">
        {/* Period */}
        <div className="md:col-span-2">
          <label className="label">Period</label>
          <div className="relative">
            <select className="input pill w-full appearance-none pr-8" value={form.period} onChange={e => set('period', e.target.value)}>
              <option>Transmission</option>
            </select>
            <i className="fa-solid fa-angle-down absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 pointer-events-none"></i>
          </div>
        </div>

        {/* Status */}
        <div className="md:col-span-2">
          <label className="label">Status</label>
          <div className="relative">
            <select className="input pill w-full appearance-none pr-8" value={form.status} onChange={e => set('status', e.target.value)}>
              <option>Waiting</option>
            </select>
            <i className="fa-solid fa-angle-down absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 pointer-events-none"></i>
          </div>
        </div>

        {/* From */}
        <div className="md:col-span-3">
          <label className="label">From</label>
          <div className="relative">
            <input type="date" className="input pill w-full pr-9" value={form.from} onChange={e => set('from', e.target.value)} />
            <i className="fa-regular fa-calendar-days absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 pointer-events-none"></i>
          </div>
        </div>
        {/* To */}
        <div className="md:col-span-3">
          <label className="label">To</label>
          <div className="relative">
            <input type="date" className="input pill w-full pr-9" value={form.to} onChange={e => set('to', e.target.value)} />
            <i className="fa-regular fa-calendar-days absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 pointer-events-none"></i>
          </div>
        </div>

        {/* Search */}
        <div className="col-span-2 md:col-span-2 flex md:justify-end">
          <button type="submit" className="btn btn-primary pill px-5">
            <i className="fa-solid fa-magnifying-glass"></i>
            <span className="ml-1">Search</span>
          </button>
        </div>
      </form>
    </div>
  )
}
