import React from 'react'
export function PagePlaceholder({ title, description, children }) {
  return (
    <div>
      <h1 className="text-2xl font-semibold text-navy-900">{title}</h1>
      <p className="mt-1 text-sm text-slate-600">{description}</p>

      <div className="mt-6 rounded-lg border border-slate-200 bg-white p-8 shadow-sm">
        <p className="text-sm text-slate-500">
          This screen is a placeholder and will be built in a later step.
        </p>
        {children}
      </div>
    </div>
  )
}
