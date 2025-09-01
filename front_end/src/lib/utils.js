export function fmtMoney(n) {
  if (n == null) return ''
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 2 }).format(n)
}

export function fmtDateTime(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  return d.toLocaleString('en-CA', { hour12: false })
}

export function withinDateRange(iso, from, to) {
  const t = new Date(iso).getTime()
  const f = new Date(from + 'T00:00:00').getTime()
  const tt = new Date(to + 'T23:59:59').getTime()
  return t >= f && t <= tt
}
