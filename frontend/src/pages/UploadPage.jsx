
import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { uploadInvoice, extractInvoice } from '../api/invoices'
import { StatusBadge } from '../components/common/StatusBadge'

export default function UploadPage() {
  const [file, setFile] = useState(null)
  const [invoice, setInvoice] = useState(null)
  const [error, setError] = useState('')

  const queryClient = useQueryClient()

  const uploadMutation = useMutation({
    mutationFn: uploadInvoice,
    onSuccess: (data) => {
  setInvoice({
    ...data,
    id: data.id ?? data.invoiceId,
    fileName: data.fileName ?? data.filename,
  })
  setError('')
},
    onError: (err) => {
      setError(
        err.response?.data?.error ||
        err.response?.data?.message ||
        'Invoice upload failed.'
      )
    },
  })

  const extractMutation = useMutation({
    mutationFn: extractInvoice,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['invoices'] })
      const updated = await queryClient.fetchQuery({
        queryKey: ['invoice', invoice.id],
        queryFn: async () => {
          const { fetchInvoice } = await import('../api/invoices')
          return fetchInvoice(invoice.id)
        },
      })
      setInvoice(updated)
      setError('')
    },
    onError: (err) => {
      setError(
        err.response?.data?.message ||
        'Invoice extraction failed. Please try again.'
      )
    },
  })

  function handleFileChange(event) {
    const selected = event.target.files?.[0]
    setInvoice(null)
    setError('')

    if (!selected) {
      setFile(null)
      return
    }

    const allowedTypes = [
      'application/pdf',
      'image/png',
      'image/jpeg',
    ]

    if (!allowedTypes.includes(selected.type)) {
      setFile(null)
      setError('Only PDF, PNG and JPEG files are allowed.')
      return
    }

    if (selected.size > 10 * 1024 * 1024) {
      setFile(null)
      setError('File size must not exceed 10 MB.')
      return
    }

    setFile(selected)
  }

  function handleUpload() {
    if (!file) return
    uploadMutation.mutate(file)
  }

  function handleExtraction() {
    if (!invoice?.id) return
    extractMutation.mutate(invoice.id)
  }

  const busy = uploadMutation.isPending || extractMutation.isPending

  return (
    <div className="max-w-3xl">
      <h1 className="text-2xl font-semibold text-navy-900">
        Upload Invoice
      </h1>
      <p className="mt-1 text-sm text-slate-600">
        Upload a supplier invoice for AI extraction and validation.
      </p>

      <div className="mt-6 rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
        <label className="block text-sm font-medium text-slate-700">
          Select invoice document
        </label>

        <input
          type="file"
          accept=".pdf,.png,.jpg,.jpeg,application/pdf,image/png,image/jpeg"
          onChange={handleFileChange}
          disabled={busy}
          className="mt-3 block w-full rounded-lg border border-slate-300 p-3 text-sm"
        />

        <p className="mt-2 text-xs text-slate-500">
          Supported formats: PDF, PNG and JPEG. Maximum size: 10 MB.
        </p>

        {file && (
          <p className="mt-3 text-sm text-slate-700">
            Selected: <strong>{file.name}</strong>
          </p>
        )}

        <button
          type="button"
          onClick={handleUpload}
          disabled={!file || busy || !!invoice}
          className="mt-5 rounded-md bg-blue-700 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-800 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {uploadMutation.isPending ? 'Uploading...' : 'Upload Invoice'}
        </button>
      </div>

      {error && (
        <div role="alert" className="mt-4 rounded-lg bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      {invoice && (
        <div className="mt-6 rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-lg font-semibold text-navy-900">
            Upload successful
          </h2>

          <p className="mt-2 text-sm text-slate-600">
            Invoice ID: <strong>{invoice.id}</strong>
          </p>

          <p className="mt-1 text-sm text-slate-600">
            File: {invoice.fileName}
          </p>

          {invoice.status && (
            <div className="mt-3">
              <StatusBadge status={invoice.status} />
            </div>
          )}

          <button
            type="button"
            onClick={handleExtraction}
            disabled={busy}
            className="mt-5 rounded-md bg-emerald-700 px-5 py-2.5 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50"
          >
            {extractMutation.isPending
              ? 'Extracting and validating...'
              : 'Extract and Validate'}
          </button>

          {extractMutation.isSuccess && (
            <p className="mt-3 text-sm text-emerald-700">
              Extraction and validation completed successfully.
            </p>
          )}
        </div>
      )}
    </div>
  )
}