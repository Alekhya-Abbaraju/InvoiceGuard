
import { api } from './client'

export async function fetchInvoices() {
  const { data } = await api.get('/invoices')
  return data
}

export async function fetchInvoice(id) {
  const { data } = await api.get(`/invoices/${id}`)
  return data
}

export async function uploadInvoice(file) {
  const formData = new FormData()
  formData.append('file', file)
  const { data } = await api.post('/invoices/upload', formData)
  return data
}

export async function extractInvoice(id) {
  const { data } = await api.post(`/invoices/${id}/extract`)
  return data
}
export async function fetchValidationFlags(id) {
  const { data } = await api.get(`/invoices/${id}/flags`)
  return data
}
export async function updateInvoiceDecision(id, decision, note) {
  const { data } = await api.put(`/invoices/${id}/decision`, {
    decision,
    note,
  })
  return data
}
export async function fetchLineItems(id) {
  const { data } = await api.get(`/invoices/${id}/line-items`)
  return data
}
export async function fetchAuditHistory(id) {
  const { data } = await api.get(`/invoices/${id}/audit`)
  return data
}