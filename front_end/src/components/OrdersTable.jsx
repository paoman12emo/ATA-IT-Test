
import React, { useState } from 'react'
import { fmtMoney, fmtDateTime } from '../lib/utils.js'

function StatusBadge({ status }) {
  return (
    <span className="chip chip-waiting">
      <i className="fa-regular fa-clock mr-1"></i> {status}
    </span>
  )
}

export default function OrdersTable({ rows }) {
  const [open, setOpen] = useState({})
  const toggle = id => setOpen(o => ({ ...o, [id]: !o[id] }))

  return (
    <div className="card overflow-hidden">
      <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between">
        <div className="text-sm text-slate-600">Search results: <span className="font-semibold">{rows.length}</span></div>
      </div>

      <div className="overflow-x-auto">
        <table className="min-w-full text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="px-3 py-2 text-left w-10"></th>
              <th className="px-3 py-2 text-left">Account</th>
              <th className="px-3 py-2 text-left">Operation</th>
              <th className="px-3 py-2 text-left">Symbol</th>
              <th className="px-3 py-2 text-left hidden sm:table-cell">Description</th>
              <th className="px-3 py-2 text-left hidden md:table-cell">Qty</th>
              <th className="px-3 py-2 text-left hidden md:table-cell">Filled Qty</th>
              <th className="px-3 py-2 text-left hidden md:table-cell">Price</th>
              <th className="px-3 py-2 text-left">Status</th>
              <th className="px-3 py-2 text-left hidden md:table-cell">Date</th>
              <th className="px-3 py-2 text-left hidden lg:table-cell">Expiration</th>
              <th className="px-3 py-2 text-left hidden lg:table-cell">No. Ref.</th>
              <th className="px-3 py-2 text-left hidden lg:table-cell">Ext. Ref.</th>
              <th className="px-3 py-2 w-10"></th>
            </tr>
          </thead>
          <tbody>
            {rows.map(row => (
              <React.Fragment key={row.id}>
                <tr className="odd:bg-white even:bg-slate-50/50">
                  <td className="px-3 py-2">
                    <button
                      className="text-primary-700 hover:text-primary-900"
                      onClick={() => toggle(row.id)}
                      aria-label="toggle row"
                    >
                      <i className={`fa-solid ${open[row.id] ? 'fa-chevron-down' : 'fa-chevron-right'}`}></i>
                    </button>
                  </td>
                  <td className="px-3 py-2 font-semibold text-primary-700 underline decoration-dotted">{row.account}</td>
                  <td className="px-3 py-2">{row.operation}</td>
                  <td className="px-3 py-2">{row.symbol}</td>
                  <td className="px-3 py-2 hidden sm:table-cell">{row.description || 'NA'}</td>
                  <td className="px-3 py-2 hidden md:table-cell">{row.qty}</td>
                  <td className="px-3 py-2 hidden md:table-cell">{row.filledQty}</td>
                  <td className="px-3 py-2 hidden md:table-cell">{fmtMoney(row.price)}</td>
                  <td className="px-3 py-2"><StatusBadge status={row.status} /></td>
                  <td className="px-3 py-2 hidden md:table-cell">{fmtDateTime(row.orderDate)}</td>
                  <td className="px-3 py-2 hidden lg:table-cell">{fmtDateTime(row.expiration)}</td>
                  <td className="px-3 py-2 hidden lg:table-cell">{row.noRef}</td>
                  <td className="px-3 py-2 hidden lg:table-cell">{row.extRef}</td>
                  <td className="px-3 py-2 text-right">
                    <button className="text-slate-400 hover:text-slate-600"><i className="fa-solid fa-ellipsis-vertical"></i></button>
                  </td>
                </tr>

                {open[row.id] && (
                  <tr>
                    <td colSpan={14} className="px-4 py-4 bg-slate-50">
                      <div className="bg-white rounded-xl border border-slate-200 p-4 space-y-3">

                        {/* Detail header line */}
                        <div className="flex flex-wrap items-center gap-3">
                          <a className="font-semibold text-primary-700 hover:underline" href="#">
                            FIRST-NAME LAST-NAME ( {row.account} - US Margin )
                          </a>
                          <button className="btn btn-outline text-xs">
                            <i className="fa-regular fa-file-lines"></i>
                            Full review details
                          </button>
                        </div>

                        {/* Detail grid */}
                        <div className="grid md:grid-cols-3 gap-6">
                          <div className="space-y-1 text-slate-700">
                            <div>Net Amount: <span className="font-semibold">{fmtMoney(row.netAmount)} USD</span></div>
                            <div>Reference Number: <span>{row.referenceNumber}</span></div>
                          </div>
                          <div className="space-y-1 text-slate-700">
                            <div>Price: <span className="font-semibold">{fmtMoney(row.price)}</span></div>
                            <div>Date / Time: <span>{fmtDateTime(row.priceTime)}</span></div>
                          </div>
                          <div className="space-y-1 text-slate-700">
                            <div>Exchange Rate: <span>{row.exchangeRate}</span></div>
                            <div>OS Limit: <span>{row.osLimit}</span></div>
                            <div>User ID: <span className="font-semibold">{row.userId}</span></div>
                          </div>
                        </div>

                        {/* Actions */}
                        <div className="flex gap-2">
                          <button className="btn btn-primary uppercase"><i className="fa-solid fa-check"></i> Accept</button>
                          <button className="btn btn-outline text-red-600 border-red-300 hover:bg-red-50 uppercase">
                            Reject <i className="fa-solid fa-angle-down"></i>
                          </button>
                        </div>

                        {/* Warnings */}
                        <div className="pt-2">
                          <div className="font-semibold text-slate-700 mb-1">Warning(s)</div>
                          <ul className="list-disc list-inside text-slate-600 space-y-1">
                            {row.warnings.map((w, i) => <li key={i}>{w}</li>)}
                          </ul>
                        </div>

                      </div>
                    </td>
                  </tr>
                )}
              </React.Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
