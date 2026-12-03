
import { useQuery } from '@tanstack/react-query'
import { fetchInvoices } from '../api/invoices'
import { StatusBadge } from '../components/common/StatusBadge'

export default function DashboardPage() {
  const { data: invoices = [], isLoading, isError } = useQuery({
    queryKey: ['invoices'],
    queryFn: fetchInvoices,
  })

  const total = invoices.length
  const green = invoices.filter(i => i.status === 'GREEN').length
  const amber = invoices.filter(i => i.status === 'AMBER').length
  const red = invoices.filter(i => i.status === 'RED').length

  if (isLoading) return <p>Loading invoices...</p>
  if (isError) return <p className="text-red-600">Unable to load invoices.</p>

  const stats = [
    { label: 'Total invoices', value: total },
    { label: 'Looks consistent', value: green },
    { label: 'Needs review', value: amber },
    { label: 'Do not approve', value: red },
  ]

  return (
    <div>
      <h1 className="text-2xl font-semibold text-navy-900">Dashboard</h1>
      <p className="mt-1 text-sm text-slate-600">
        Overview of uploaded and validated invoices.
      </p>

      <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {stats.map(stat => (
          <div key={stat.label} className="rounded-lg border bg-white p-5 shadow-sm">
            <p className="text-sm text-slate-500">{stat.label}</p>
            <p className="mt-2 text-3xl font-semibold text-navy-900">
              {stat.value}
            </p>
          </div>
        ))}
      </div>

      <div className="mt-8 rounded-lg border bg-white p-5 shadow-sm">
        <h2 className="text-lg font-semibold text-navy-900">
          Recent invoices
        </h2>

        {invoices.length === 0 ? (
          <p className="mt-4 text-sm text-slate-500">No invoices uploaded yet.</p>
        ) : (
          <div className="mt-4 overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b text-slate-500">
                <tr>
                  <th className="p-3">Vendor</th>
                  <th className="p-3">Invoice number</th>
                  <th className="p-3">Total</th>
                  <th className="p-3">Status</th>
                </tr>
              </thead>
              <tbody>
                {invoices.slice(-5).reverse().map(invoice => (
                  <tr key={invoice.id} className="border-b">
                    <td className="p-3">{invoice.vendor || 'Not extracted'}</td>
                    <td className="p-3">{invoice.invoiceNumber || '—'}</td>
                    <td className="p-3">
                      {invoice.total != null
                        ? `${invoice.currency || ''} ${invoice.total}`
                        : '—'}
                    </td>
                    <td className="p-3">
                      <StatusBadge status={invoice.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
