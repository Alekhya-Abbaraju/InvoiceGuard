import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  fetchInvoice,
  fetchValidationFlags,
  fetchLineItems,
  fetchAuditHistory,
  updateInvoiceDecision,
} from '../api/invoices'
import { StatusBadge } from '../components/common/StatusBadge'
import {
  ShieldAlert,
  AlertTriangle,
  CircleCheck,
  Check,
  X,
  Eye,
} from 'lucide-react'

export default function InvoiceReviewPage() {
  const { id } = useParams()
  const queryClient = useQueryClient()
  const [note, setNote] = useState('')

  const { data, isLoading, isError } = useQuery({
    queryKey: ['invoice-review', id],
    queryFn: async () => {
      const [invoice, flags] = await Promise.all([
        fetchInvoice(id),
        fetchValidationFlags(id),
      ])
      return { invoice, flags }
    },
  })
  const { data: lineItems = [] } = useQuery({
  queryKey: ['lineItems', id],
  queryFn: () => fetchLineItems(id),
  enabled: Boolean(id),
})
const { data: auditEvents = [] } = useQuery({
  queryKey: ['auditHistory', id],
  queryFn: () => fetchAuditHistory(id),
  enabled: Boolean(id),
})

  const decisionMutation = useMutation({
    mutationFn: ({ decision, note }) =>
      updateInvoiceDecision(id, decision, note),

    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invoice-review', id] })
      queryClient.invalidateQueries({ queryKey: ['invoices'] })
      queryClient.invalidateQueries({ queryKey: ['auditHistory', id] })
      setNote('')
    },
  })

  if (isLoading) return <p>Loading invoice details...</p>

  if (isError) {
    return <p className="text-red-600">Unable to load invoice details.</p>
  }

  const { invoice, flags } = data
  const isRed = invoice.status === 'RED'

  const details = [
    ['Vendor', invoice.vendor],
    ['Invoice Number', invoice.invoiceNumber],
    ['Invoice Date', invoice.invoiceDate],
    ['Due Date', invoice.dueDate],
    ['Currency', invoice.currency],
    ['Subtotal', invoice.subtotal],
    ['Tax', invoice.tax],
    ['Total', invoice.total],
    ['Bank Account', invoice.bankAccount],
    ['Purchase Order', invoice.poNumber],
  ]

  function handleDecision(decision) {
    decisionMutation.mutate({
      decision,
      note: note.trim(),
    })
  }

  return (
    <div className="space-y-6">
      <div>
        <Link to="/history" className="text-sm text-blue-700 hover:underline">
          ← Back to Invoice History
        </Link>

        <h1 className="mt-3 text-2xl font-semibold">Invoice Review</h1>
        <p className="mt-1 text-sm text-slate-600">
          Review extracted invoice information and validation results.
        </p>
      </div>

      <section className="rounded-lg border bg-white p-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-lg font-semibold">Invoice #{invoice.id}</h2>
          <StatusBadge status={invoice.status} />
        </div>

        <p className="mt-2 text-sm text-slate-600">
          Decision: <strong>{invoice.decision || 'PENDING'}</strong>
        </p>

        {invoice.decisionNote && (
          <p className="mt-2 text-sm text-slate-700">
            Clerk note: {invoice.decisionNote}
          </p>
        )}
      </section>

      <section className="rounded-lg border bg-white p-5">
        <h2 className="text-lg font-semibold">Extracted Invoice Details</h2>

        <div className="mt-4 grid gap-4 sm:grid-cols-2">
          {details.map(([label, value]) => (
            <div key={label} className="border-b pb-2">
              <p className="text-sm text-slate-500">{label}</p>
              <p className="mt-1 font-medium">
                {value ?? 'Not available'}
              </p>
            </div>
          ))}
        </div>
      </section>
      <section className="rounded-xl border bg-white p-5 shadow-sm">
  <h2 className="text-lg font-semibold">Invoice Line Items</h2>

  {lineItems.length === 0 ? (
    <p className="mt-3 text-sm text-slate-500">
      No line items available.
    </p>
  ) : (
    <div className="mt-4 overflow-x-auto">
      <table className="w-full text-left text-sm">
        <thead className="border-b bg-slate-50 text-slate-600">
          <tr>
            <th className="p-3">Description</th>
            <th className="p-3">Quantity</th>
            <th className="p-3">Unit Price</th>
            <th className="p-3">Line Total</th>
          </tr>
        </thead>
        <tbody>
          {lineItems.map(item => (
            <tr key={item.id} className="border-b">
              <td className="p-3 font-medium">{item.description}</td>
              <td className="p-3">{item.quantity}</td>
              <td className="p-3">{item.unitPrice}</td>
              <td className="p-3 font-semibold">{item.lineTotal}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )}
</section>

      <section className="rounded-xl border bg-white p-5 shadow-sm">
        <div className="flex items-center gap-2">
          <ShieldAlert className="h-5 w-5 text-slate-600" />
          <h2 className="text-lg font-semibold">Validation Results</h2>
        </div>

        {flags.length === 0 && invoice.status === 'GREEN' ? (
          <div className="mt-4 flex items-center gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4">
            <CircleCheck className="h-6 w-6 text-emerald-600" />
            <div>
              <p className="font-semibold text-emerald-800">All checks passed</p>
              <p className="text-sm text-emerald-700">
                No validation issues found.
              </p>
            </div>
          </div>
                ) : flags.length > 0 ? (
          <div className="mt-4 space-y-3">
            {flags.map(flag => {
              const isCritical = flag.severity === 'RED'
              const Icon = isCritical ? ShieldAlert : AlertTriangle

              const categoryLabels = {
                DUPLICATE: 'Duplicate invoice',
                TOTAL_MISMATCH: 'Total mismatch',
                REQUIRED_FIELD: 'Missing required information',
                LOW_CONFIDENCE: 'Low extraction confidence',
              }

              return (
                <div
                  key={flag.id}
                  className={`flex gap-3 rounded-lg border p-4 ${
                    isCritical
                      ? 'border-rose-200 bg-rose-50'
                      : 'border-amber-200 bg-amber-50'
                  }`}
                >
                  <Icon
                    className={`mt-0.5 h-5 w-5 shrink-0 ${
                      isCritical ? 'text-rose-600' : 'text-amber-600'
                    }`}
                  />

                  <div>
                    <p className="font-semibold text-slate-800">
                      {categoryLabels[flag.category] ||
                        flag.category.replaceAll('_', ' ')}
                    </p>
                    <p className="mt-1 text-sm text-slate-700">
                      {flag.message}
                    </p>
                  </div>
                </div>
              )
            })}
          </div>
        ) : (
          <div className="mt-4 rounded-lg border border-amber-200 bg-amber-50 p-4">
            <p className="font-semibold text-amber-800">
              Validation not completed
            </p>
            <p className="mt-1 text-sm text-amber-700">
              No validation results are available. Please verify the extracted
              invoice information manually.
            </p>
          </div>
        )}
      </section>

      <section className="rounded-xl border bg-white p-5 shadow-sm">
        <h2 className="text-lg font-semibold">Clerk Decision</h2>
        <p className="mt-1 text-sm text-slate-600">
          Review the invoice and record your decision.
        </p>

        <label className="mt-4 block text-sm font-medium text-slate-700">
          Decision note
        </label>

        <textarea
          value={note}
          onChange={event => setNote(event.target.value)}
          placeholder="Enter the reason for your decision..."
          rows={3}
          className="mt-2 w-full rounded-lg border border-slate-300 p-3 text-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-100"
        />

        {isRed && (
          <p className="mt-3 text-sm text-rose-700">
            This invoice has critical validation issues. Approval is disabled.
          </p>
        )}

        {decisionMutation.isError && (
          <p className="mt-3 text-sm text-rose-700">
            {decisionMutation.error?.response?.data?.error ||
              'Unable to save the decision. Please try again.'}
          </p>
        )}

        {decisionMutation.isSuccess && (
          <p className="mt-3 text-sm text-emerald-700">
            Decision saved successfully.
          </p>
        )}

        {invoice.decision === 'APPROVED' ? (
  <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-4">
    <p className="font-semibold text-emerald-800">
      ✓ Invoice approved
    </p>
    <p className="mt-1 text-sm text-emerald-700">
      This invoice has already been approved by the clerk.
    </p>
  </div>
) : invoice.decision === 'REJECTED' ? (
  <div className="rounded-lg border border-rose-200 bg-rose-50 p-4">
    <p className="font-semibold text-rose-800">
      ✕ Invoice rejected
    </p>
    <p className="mt-1 text-sm text-rose-700">
      This invoice has already been rejected by the clerk.
    </p>
  </div>
) : (
  <div className="mt-4 flex flex-wrap gap-3">
    <button
      onClick={() => handleDecision('APPROVED')}
      disabled={isRed || decisionMutation.isPending}
      className="inline-flex items-center gap-2 rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
    >
      <Check className="h-4 w-4" />
      Approve
    </button>

    <button
      onClick={() => handleDecision('REJECTED')}
      disabled={decisionMutation.isPending}
      className="inline-flex items-center gap-2 rounded-lg bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-700 disabled:opacity-50"
    >
      <X className="h-4 w-4" />
      Reject
    </button>

    <button
      onClick={() => handleDecision('NEEDS_REVIEW')}
      disabled={decisionMutation.isPending}
      className="inline-flex items-center gap-2 rounded-lg border border-amber-300 bg-amber-50 px-4 py-2 text-sm font-semibold text-amber-800 hover:bg-amber-100 disabled:opacity-50"
    >
      <Eye className="h-4 w-4" />
      Needs Review
    </button>
  </div>
)}
      </section>
      <section className="rounded-xl border bg-white p-5 shadow-sm">
  <h2 className="text-lg font-semibold">Audit History</h2>
  <p className="mt-1 text-sm text-slate-500">
    Track all decisions recorded for this invoice.
  </p>

  {auditEvents.length === 0 ? (
    <p className="mt-4 text-sm text-slate-500">
      No audit events recorded yet.
    </p>
  ) : (
    <div className="mt-4 space-y-3">
      {auditEvents.map(event => (
        <div key={event.id} className="rounded-lg border p-4">
          <div className="flex flex-wrap justify-between gap-2">
            <span className="font-semibold text-slate-800">
              {event.action}
            </span>
            <span className="text-xs text-slate-500">
              {event.createdAt
                ? new Date(event.createdAt).toLocaleString()
                : ''}
            </span>
          </div>

          <p className="mt-2 text-sm text-slate-600">
            {event.oldValue || '—'} → {event.newValue || '—'}
          </p>

          {event.note && (
            <p className="mt-1 text-sm text-slate-500">
              Note: {event.note}
            </p>
          )}

          <p className="mt-2 text-xs text-slate-400">
            Actor: {event.actor}
          </p>
        </div>
      ))}
    </div>
  )}
</section>
    </div>
  )
}
