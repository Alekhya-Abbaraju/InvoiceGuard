
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { fetchInvoices } from '../api/invoices'
import { StatusBadge } from '../components/common/StatusBadge'

export default function InvoiceHistoryPage() {
  const { data: invoices = [], isLoading, isError } = useQuery({
    queryKey: ['invoices'],
    queryFn: fetchInvoices,
  })

  if (isLoading) return <p>Loading invoice history...</p>

  if (isError) {
    return <p className="text-red-600">Unable to load invoice history.</p>
  }

  return (
    <div>
      <h1 className="text-2xl font-semibold text-navy-900">
        Invoice History
      </h1>

      <p className="mt-1 text-sm text-slate-600">
        Previously uploaded invoices and their validation results.
      </p>

      <div className="mt-6 overflow-x-auto rounded-lg border bg-white shadow-sm">
        <table className="w-full text-left text-sm">
          <thead className="border-b bg-slate-50 text-slate-600">
            <tr>
              <th className="p-4">Invoice ID</th>
              <th className="p-4">Vendor</th>
              <th className="p-4">Invoice Number</th>
              <th className="p-4">Date</th>
              <th className="p-4">Total</th>
              <th className="p-4">Status</th>
              <th className="p-4">Decision</th>
              <th className="p-4">Action</th>
            </tr>
          </thead>

          <tbody>
            {invoices.length === 0 ? (
              <tr>
                <td colSpan="8" className="p-6 text-center text-slate-500">
                  No invoices uploaded yet.
                </td>
              </tr>
            ) : (
              [...invoices].reverse().map(invoice => (
                <tr key={invoice.id} className="border-b hover:bg-slate-50">
                  <td className="p-4">{invoice.id}</td>
                  <td className="p-4">{invoice.vendor || 'Not extracted'}</td>
                  <td className="p-4">{invoice.invoiceNumber || '—'}</td>
                  <td className="p-4">{invoice.invoiceDate || '—'}</td>
                  <td className="p-4">
                    {invoice.total != null
                      ? `${invoice.currency || ''} ${invoice.total}`
                      : '—'}
                  </td>
                  <td className="p-4">
                    <StatusBadge status={invoice.status} />
                  </td>
                  <td className="p-4">{invoice.decision || 'PENDING'}</td>
                  <td className="p-4">
                    <Link
                      to={`/invoices/${invoice.id}`}
                      className="font-medium text-blue-700 hover:underline"
                    >
                      View
                    </Link>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}
