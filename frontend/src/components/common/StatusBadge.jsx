
import {
  CircleCheck,
  ShieldAlert,
  AlertTriangle,
} from 'lucide-react'

const STATUS_CONFIG = {
  GREEN: {
    label: 'Looks consistent',
    icon: CircleCheck,
    classes: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  },
  AMBER: {
    label: 'Needs review',
    icon: AlertTriangle,
    classes: 'bg-amber-50 text-amber-700 border-amber-200',
  },
  RED: {
    label: 'Do not approve',
    icon: ShieldAlert,
    classes: 'bg-rose-50 text-rose-700 border-rose-200',
  },
}

export function StatusBadge({ status, label, className = '' }) {
  const config = STATUS_CONFIG[status]

  if (!config) return null

  const Icon = config.icon

  return (
    <span
      className={`inline-flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-semibold shadow-sm ${config.classes} ${className}`}
    >
      <Icon className="h-4 w-4" strokeWidth={2.2} aria-hidden="true" />
      {label ?? config.label}
    </span>
  )
}
